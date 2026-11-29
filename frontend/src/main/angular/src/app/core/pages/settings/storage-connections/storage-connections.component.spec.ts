import {ComponentFixture, TestBed} from '@angular/core/testing';

import {StorageConnectionsComponent} from './storage-connections.component';
import {By} from "@angular/platform-browser";
import {DebugElement} from "@angular/core";

describe('StorageConnectionsComponent', () => {
  let component: StorageConnectionsComponent;
  let fixture: ComponentFixture<StorageConnectionsComponent>;

  class Page {

    get storageConnections(): HTMLElement {
      return this.getElementByTestId('storage-connections');
    }

    private getElementByTestId(testId: string): HTMLElement {
      const debugElement: DebugElement =
        fixture.debugElement.query(By.css('[data-testid="' + testId + '"]'));
      return debugElement?.nativeElement;
    }
  }

  const page = new Page();

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StorageConnectionsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(StorageConnectionsComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show storage connections given not loading', () => {
    component.storageConnectionsAreLoading.set(false);
    fixture.detectChanges();

    expect(page.storageConnections).not.toBeUndefined();
  })

  it('should hide storage connections given loading', () => {
    component.storageConnectionsAreLoading.set(true);
    fixture.detectChanges();

    expect(page.storageConnections).toBeUndefined();
  })
});
