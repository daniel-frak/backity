import {ChangeDetectionStrategy, Component, signal} from '@angular/core';
import {AutoLayoutComponent} from "@app/shared/components/auto-layout/auto-layout.component";
import {LoadedContentComponent} from "@app/shared/components/loaded-content/loaded-content.component";
import {SectionComponent} from "@app/shared/components/section/section.component";

@Component({
  selector: 'app-storage-connections',
  imports: [
    AutoLayoutComponent,
    LoadedContentComponent,
    SectionComponent
  ],
  templateUrl: './storage-connections.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrl: './storage-connections.component.scss',
})
export class StorageConnectionsComponent {

  storageConnectionsAreLoading = signal(false);
}
