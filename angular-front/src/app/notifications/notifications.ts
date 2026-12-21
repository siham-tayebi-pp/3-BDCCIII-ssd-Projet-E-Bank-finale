import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { CreditApi } from '../services/credit-api';

@Component({
  selector: 'app-notifications',
  imports: [DatePipe],
  template: `
  <div class="p-3">
    <h3>Mes notifications</h3>
    @for (n of items(); track n.id) {
      <div class="alert alert-info">{{n.message}} <small class="text-muted">({{n.createdAt | date:'short'}})</small></div>
    } @empty { <p>Aucune notification.</p> }
  </div>`,
})
export class Notifications {
  items = signal<any[]>([]);
  constructor() { inject(CreditApi).notifications().subscribe(d => this.items.set(d)); }
}
