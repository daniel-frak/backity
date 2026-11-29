import {ChangeDetectionStrategy, Component, input} from '@angular/core';
import {StorageConnectionStatus} from "@backend";
import {NgClass} from "@angular/common";

@Component({
    selector: 'app-storage-connection-status-badge',
    imports: [
        NgClass
    ],
    templateUrl: './storage-connection-status-badge.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    styleUrl: './storage-connection-status-badge.component.scss'
})
export class StorageConnectionStatusBadgeComponent {

  readonly status = input<StorageConnectionStatus>();

  getBadgeClass(): string {
    switch (this.status()) {
      case StorageConnectionStatus.Connected:
        return 'bg-secondary';
      case StorageConnectionStatus.NotConnected:
        return 'bg-danger';
      default:
        return 'bg-secondary';
    }
  }
}
