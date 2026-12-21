import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { CreditApi } from '../services/credit-api';


@Component({
  selector: 'app-notifications',
  imports: [DatePipe],
  templateUrl: './notifications.html',})
export class Notifications {
  items = signal<any[]>([]);
  error = signal('');
  constructor() {
    inject(CreditApi).notifications().subscribe({
      next: d => this.items.set(d),
      error: e => this.error.set('Erreur ' + e.status),
    });
  }
}
