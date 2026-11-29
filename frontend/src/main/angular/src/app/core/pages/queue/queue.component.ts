import {ChangeDetectionStrategy, Component, OnInit, signal} from '@angular/core';
import {
  FileBackupMessageTopics,
  FileCopiesClient,
  FileCopyReplicationProgressUpdatedEvent,
  FileCopyStatus,
  FileCopyStatusChangedEvent,
  FileCopyWithContext,
  StorageConnectionsClient,
  StorageConnectionStatus,
  StorageConnectionStatusesResponse
} from "@backend";
import {firstValueFrom} from "rxjs";
import {NotificationService} from "@app/shared/services/notification/notification.service";
import {PageHeaderComponent} from "@app/shared/components/page-header/page-header.component";
import {SectionComponent} from "@app/shared/components/section/section.component";
import {LoadedContentComponent} from "@app/shared/components/loaded-content/loaded-content.component";
import {ButtonComponent} from "@app/shared/components/button/button.component";
import {PaginationComponent} from "@app/shared/components/pagination/pagination.component";
import {DatePipe} from "@angular/common";
import {IconItemComponent} from "@app/shared/components/icon-item/icon-item.component";
import {NamedValueComponent} from "@app/shared/components/named-value/named-value.component";
import {
  StorageConnectionStatusBadgeComponent
} from "@app/core/components/storage-connection-status-badge/storage-connection-status-badge.component";
import {
  FileCopyStatusBadgeComponent
} from "@app/core/components/file-copy-status-badge/file-copy-status-badge.component";
import {
  SourceFileVersionBadgeComponent
} from "@app/core/components/game-file-version-badge/source-file-version-badge.component";
import {ProgressBarComponent} from "@app/shared/components/progress-bar/progress-bar.component";
import {AutoLayoutComponent} from "@app/shared/components/auto-layout/auto-layout.component";
import {
  NamedValueContainerComponent
} from "@app/shared/components/named-value-container/named-value-container.component";
import {Page} from "@app/shared/components/table/page";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";
import {MessageService} from "@app/shared/backend/services/message.service";

@Component({
  selector: 'app-queue',
  imports: [
    PageHeaderComponent,
    SectionComponent,
    LoadedContentComponent,
    ButtonComponent,
    PaginationComponent,
    IconItemComponent,
    NamedValueComponent,
    StorageConnectionStatusBadgeComponent,
    FileCopyStatusBadgeComponent,
    SourceFileVersionBadgeComponent,
    ProgressBarComponent,
    DatePipe,
    AutoLayoutComponent,
    NamedValueContainerComponent
  ],
  templateUrl: './queue.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrl: './queue.component.scss'
})
export class QueueComponent implements OnInit {

  fileCopiesAreLoading = signal(false);
  fileCopyWithContextPage =
    signal<Page<FileCopyWithContext> | undefined>(undefined);
  pageNumber = signal(1);
  pageSize = signal(3);
  storageConnectionStatusesById =
    signal<Map<string, StorageConnectionStatus>>(new Map());

  constructor(private readonly fileCopiesClient: FileCopiesClient,
              private readonly storageConnectionsClient: StorageConnectionsClient,
              private readonly messageService: MessageService,
              private readonly notificationService: NotificationService) {
    this.messageService.watch<FileCopyStatusChangedEvent>(FileBackupMessageTopics.TopicBackupsStatusChanged)
      .pipe(takeUntilDestroyed())
      .subscribe(event => this.onStatusChanged(event));
    this.messageService.watch<FileCopyReplicationProgressUpdatedEvent>(
      FileBackupMessageTopics.TopicBackupsProgressUpdate)
      .pipe(takeUntilDestroyed())
      .subscribe(event => this.onReplicationProgressChanged(event));
  }

  ngOnInit(): void {
    void this.refresh();
  }

  readonly refreshAction: () => Promise<void> = () => this.refresh();

  async refresh(): Promise<void> {
    if (this.fileCopiesAreLoading()) {
      return;
    }
    this.fileCopiesAreLoading.set(true);
    try {
      const [fileCopyWithContextPage, storageConnectionStatusesResponse]:
        [Page<FileCopyWithContext>, StorageConnectionStatusesResponse] = await Promise.all([
        firstValueFrom(this.fileCopiesClient.getFileCopyQueue({
          page: this.pageNumber() - 1,
          size: this.pageSize()
        })),
        firstValueFrom(this.storageConnectionsClient.getStorageConnectionStatuses())
      ]);
      this.fileCopyWithContextPage.set(fileCopyWithContextPage);
      this.storageConnectionStatusesById.set(new Map<string, StorageConnectionStatus>(
        Object.entries(storageConnectionStatusesResponse.statuses)));
    } catch (error) {
      this.notificationService.showFailure('Error fetching enqueued files', error);
    } finally {
      this.fileCopiesAreLoading.set(false);
    }
  }

  onClickCancelBackup(fileCopyWithContext: FileCopyWithContext): () => Promise<void> {
    return async () => this.cancelBackup(fileCopyWithContext);
  }

  async cancelBackup(fileCopyWithContext: FileCopyWithContext): Promise<void> {
    try {
      await firstValueFrom(this.fileCopiesClient.cancelFileCopy(fileCopyWithContext.fileCopy.id));
      this.notificationService.showSuccess("Backup canceled");
    } catch (error) {
      this.notificationService.showFailure(
        'An error occurred while trying to cancel the backup', fileCopyWithContext, error);
    } finally {
      await this.refresh();
    }
  }

  getStorageConnectionStatus(storageConnectionId: string): StorageConnectionStatus | undefined {
    return this.storageConnectionStatusesById().get(storageConnectionId);
  }

  onReplicationProgressChanged(event: FileCopyReplicationProgressUpdatedEvent) {
    this.fileCopyWithContextPage.update(page => {
      if (!page) {
        return page;
      }
      const foundFileCopyWithContext: FileCopyWithContext | undefined =
        this.findFileCopyWithContext(page, event.fileCopyId);
      if (!foundFileCopyWithContext) {
        return page;
      }
      const indexInPage: number = this.getIndexInPage(page, foundFileCopyWithContext);
      const newContent: FileCopyWithContext[] = [...page.content];
      newContent[indexInPage] = this.getWithUpdatedProgress(foundFileCopyWithContext, event);
      return {...page, content: newContent};
    });
  }

  private getWithUpdatedProgress(foundFileCopyWithContext: FileCopyWithContext,
                                 event: FileCopyReplicationProgressUpdatedEvent): FileCopyWithContext {
    return {
      ...foundFileCopyWithContext,
      progress: {
        percentage: event.percentage,
        timeLeftSeconds: event.timeLeftSeconds
      }
    };
  }

  private onStatusChanged(event: FileCopyStatusChangedEvent) {
    this.fileCopyWithContextPage.update(page => {
      if (!page) {
        return page;
      }
      const foundFileCopyWithContext: FileCopyWithContext | undefined =
        this.findFileCopyWithContext(page, event.fileCopyId);
      if (!foundFileCopyWithContext) {
        return page;
      }
      const indexInPage: number = this.getIndexInPage(page, foundFileCopyWithContext);
      const newContent: FileCopyWithContext[] = [...page.content];
      if (event.newStatus == FileCopyStatus.InProgress) {
        newContent[indexInPage] = this.getWithUpdatedStatusAndProgress(foundFileCopyWithContext);
      } else if (event.newStatus != FileCopyStatus.Enqueued && event.newStatus != FileCopyStatus.InProgress) {
        // Remove the FileCopy from the queue:
        newContent.splice(indexInPage, 1);
      }

      return {...page, content: newContent};
    });
  }

  private getWithUpdatedStatusAndProgress(foundFileCopyWithContext: FileCopyWithContext): FileCopyWithContext {
    return {
      ...foundFileCopyWithContext,
      fileCopy: {
        ...foundFileCopyWithContext.fileCopy,
        status: FileCopyStatus.InProgress
      },
      // We might have gotten the status change and progress update events out of order, in which case we don't want
      // to reset the progress on status change:
      progress: foundFileCopyWithContext.progress ?? {
        percentage: 0,
        timeLeftSeconds: 0
      }
    };
  }

  private findFileCopyWithContext(page: Page<FileCopyWithContext>, fileCopyId: string)
    : FileCopyWithContext | undefined {
    return page.content
      .find(fileCopyWithContext => fileCopyWithContext?.fileCopy.id == fileCopyId);
  }

  private getIndexInPage(page: Page<FileCopyWithContext>, foundFileCopyWithContext: FileCopyWithContext) {
    return page.content.findIndex(item => item.fileCopy.id == foundFileCopyWithContext.fileCopy.id);
  }
}
