import {ComponentFixture, TestBed} from '@angular/core/testing';

import {StorageConnectionStatusBadgeComponent} from './storage-connection-status-badge.component';
import {StorageConnectionStatus} from "@backend";

describe('StorageConnectionStatusBadgeComponent', () => {
  let component: StorageConnectionStatusBadgeComponent;
  let fixture: ComponentFixture<StorageConnectionStatusBadgeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StorageConnectionStatusBadgeComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(StorageConnectionStatusBadgeComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    fixture.detectChanges();

    expect(component).toBeTruthy();
  });

  it('should render storage connection status given not connected', () => {
    fixture.componentRef.setInput('status', StorageConnectionStatus.NotConnected);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('NOT_CONNECTED');
    expect(fixture.nativeElement.querySelector('.badge')?.classList).toContain('bg-danger');
  })

  it('should render storage connection status given connected', () => {
    fixture.componentRef.setInput('status', StorageConnectionStatus.Connected);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('CONNECTED');
    expect(fixture.nativeElement.querySelector('.badge')?.classList).toContain('bg-secondary');
  })

  it('should render default storage connection status given status is undefined', () => {
    fixture.componentRef.setInput('status', undefined);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Connection status unknown');
    expect(fixture.nativeElement.querySelector('.badge')?.classList).toContain('bg-secondary');
  })
});
