import { Injectable, signal } from '@angular/core';
import Keycloak from 'keycloak-js';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private kc = new Keycloak({ url: 'http://localhost:8180', realm: 'enset-bdcc-realme', clientId: 'ecom-client-ang' });
  authenticated = signal(false);
  username = signal('');
  roles = signal<string[]>([]);

  async init() {
    const ok = await this.kc.init({ onLoad: 'check-sso', checkLoginIframe: false });
    this.authenticated.set(ok);
    if (ok) {
      this.username.set(this.kc.tokenParsed?.['preferred_username'] ?? '');
      this.roles.set(this.kc.tokenParsed?.['realm_access']?.['roles'] ?? []);
    }
  }
  login() { return this.kc.login({ redirectUri: window.location.origin }); }
  logout() { return this.kc.logout({ redirectUri: window.location.origin }); }
  hasRole(r: string) { return this.roles().includes(r); }

  async getToken(): Promise<string | undefined> {
    if (!this.kc.authenticated) return undefined;
    try { await this.kc.updateToken(30); } catch { this.kc.login(); }
    return this.kc.token;
  }
}
