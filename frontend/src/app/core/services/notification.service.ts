import { Injectable, signal } from '@angular/core';

export interface Notice {
  id: number;
  type: 'success' | 'error' | 'info';
  message: string;
}

/** Simple in-memory toast queue used across pages to surface API success/error messages. */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  private nextId = 1;
  readonly notices = signal<Notice[]>([]);

  success(message: string): void {
    this.push('success', message);
  }

  error(message: string): void {
    this.push('error', message);
  }

  info(message: string): void {
    this.push('info', message);
  }

  dismiss(id: number): void {
    this.notices.update((list) => list.filter((n) => n.id !== id));
  }

  /** Extracts a readable message from an HttpErrorResponse-shaped error. */
  extractErrorMessage(err: any): string {
    const body = err?.error;
    if (body?.fieldErrors) {
      const firstField = Object.keys(body.fieldErrors)[0];
      return `${firstField}: ${body.fieldErrors[firstField]}`;
    }
    if (body?.message) {
      return body.message;
    }
    if (err?.message) {
      return err.message;
    }
    return 'Something went wrong. Please try again.';
  }

  private push(type: Notice['type'], message: string): void {
    const id = this.nextId++;
    this.notices.update((list) => [...list, { id, type, message }]);
    setTimeout(() => this.dismiss(id), 5000);
  }
}
