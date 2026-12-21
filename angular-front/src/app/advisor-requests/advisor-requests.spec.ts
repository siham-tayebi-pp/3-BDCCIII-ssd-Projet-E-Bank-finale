import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdvisorRequests } from './advisor-requests';

describe('AdvisorRequests', () => {
  let component: AdvisorRequests;
  let fixture: ComponentFixture<AdvisorRequests>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdvisorRequests],
    }).compileComponents();

    fixture = TestBed.createComponent(AdvisorRequests);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
