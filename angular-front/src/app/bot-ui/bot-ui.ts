import { Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpEventType } from '@angular/common/http';
import { MarkdownComponent } from 'ngx-markdown';

interface ChatMessage {
  role: 'user' | 'bot';
  text: string;
  streaming?: boolean;
  error?: boolean;
}

@Component({
  selector: 'app-bot-ui',
  imports: [FormsModule, MarkdownComponent],
  templateUrl: './bot-ui.html',
  styleUrl: './bot-ui.css',
})
export class BotUi {
  private http = inject(HttpClient);
  private scroller = viewChild<ElementRef<HTMLElement>>('scroller');

  query = '';
  messages = signal<ChatMessage[]>([]);
  sending = signal(false);

  readonly suggestions = [
    'Quel est le solde de mes comptes ?',
    'Comment demander un crédit ?',
    'Où en est ma dernière demande ?',
  ];

  send(text?: string) {
    const question = (text ?? this.query).trim();
    if (!question || this.sending()) return;

    this.query = '';
    this.sending.set(true);
    this.messages.update(m => [
      ...m,
      { role: 'user', text: question },
      { role: 'bot', text: '', streaming: true },
    ]);
    this.scrollDown();

    this.http.get(
      'http://localhost:9999/EBANK-BOT/chat-streaming?query=' + encodeURIComponent(question),
      { responseType: 'text', observe: 'events', reportProgress: true }
    ).subscribe({
      next: event => {
        if (event.type === HttpEventType.DownloadProgress) {
          this.updateBot({ text: event.partialText ?? '' });
        } else if (event.type === HttpEventType.Response) {
          this.updateBot({ text: event.body ?? '', streaming: false });
        }
        this.scrollDown();
      },
      error: e => {
        this.updateBot({
          text: e.status === 401
            ? 'Session expirée, reconnectez-vous pour continuer.'
            : "Désolé, je n'ai pas pu répondre (erreur " + e.status + ").",
          streaming: false,
          error: true,
        });
        this.sending.set(false);
      },
      complete: () => {
        this.updateBot({ streaming: false });
        this.sending.set(false);
      },
    });
  }

  onKey(event: KeyboardEvent) {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.send();
    }
  }

  clear() {
    if (this.sending()) return;
    this.messages.set([]);
  }

  private updateBot(patch: Partial<ChatMessage>) {
    this.messages.update(m => {
      const copy = [...m];
      const last = copy.length - 1;
      if (last >= 0 && copy[last].role === 'bot') copy[last] = { ...copy[last], ...patch };
      return copy;
    });
  }

  private scrollDown() {
    setTimeout(() => {
      const el = this.scroller()?.nativeElement;
      if (el) el.scrollTop = el.scrollHeight;
    });
  }
}
