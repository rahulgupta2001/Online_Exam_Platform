import { Injectable } from '@angular/core';

const USER = 'q_user';

@Injectable({
  providedIn: 'root'
})
export class UserStorage {

  constructor() { }

  static saveUser(user: any): void {
    localStorage.setItem(USER, JSON.stringify(user));
  }

  static getUser(): any {
    const stored = localStorage.getItem(USER);
    if (!stored) return null;
    try {
      return JSON.parse(stored);
    } catch (e) {
      return null;
    }
  }

  static getUserId(): number | null {
    const user = this.getUser();
    return user?.id ?? null;  // ✅ Return number or null
  }

  static getUserRole(): string {
    const user = this.getUser();
    return user?.role ?? '';
  }

  static isAdminLoggedIn(): boolean {
    return this.getUserRole() === 'ADMIN';
  }

  static isUserLoggedIn(): boolean {
    return this.getUserRole() === 'USER';
  }

  static signOut(): void {
    localStorage.removeItem(USER);
  }
}
