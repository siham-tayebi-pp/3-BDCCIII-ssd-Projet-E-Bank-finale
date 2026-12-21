import { TestBed } from '@angular/core/testing';

import { CreditApi } from './credit-api';

describe('CreditApi', () => {
  let service: CreditApi;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(CreditApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
