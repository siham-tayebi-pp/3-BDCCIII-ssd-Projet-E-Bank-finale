import { Component, inject, signal } from '@angular/core';
import { CreditApi } from '../services/credit-api';

@Component({
  selector: 'app-telegram-link',
  template: `
  <div class="p-3">
    <h3>Associer mon compte Telegram</h3>
    <p>1. Cliquez sur « Générer un code ». 2. Ouvrez le bot Telegram et envoyez <code>/link CODE</code>.</p>
    <button class="btn btn-primary" (click)="gen()">Générer un code</button>
    @if (code()) { <div class="alert alert-success mt-3">Votre code : <b class="fs-4">{{code()}}</b> (valable 10 minutes)</div> }
  </div>`,
})
export class TelegramLink {
  private api = inject(CreditApi);
  code = signal('');
  gen() { this.api.linkCode().subscribe(r => this.code.set(r.code)); }
}
