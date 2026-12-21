import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TelegramLink } from './telegram-link';

describe('TelegramLink', () => {
  let component: TelegramLink;
  let fixture: ComponentFixture<TelegramLink>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TelegramLink],
    }).compileComponents();

    fixture = TestBed.createComponent(TelegramLink);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
