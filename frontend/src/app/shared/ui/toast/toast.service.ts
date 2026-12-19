import { Injectable, signal } from '@angular/core';

export type ToastType = 'success' | 'error' | 'info' | 'warning';

export interface Toast {
  id: string;
  type: ToastType;
  message: string;
  duration?: number;
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  private toasts = signal<Toast[]>([]);
  readonly list = this.toasts.asReadonly();
  private id = 0;

  show(message: string, type: ToastType = 'info', duration = 4000) {
    const toast: Toast = { id: String(++this.id), type, message, duration };
    this.toasts.update((t) => [...t, toast]);
    if (duration > 0) {
      setTimeout(() => this.remove(toast.id), duration);
    }
    return toast.id;
  }

  success(message: string, duration?: number) {
    return this.show(message, 'success', duration);
  }

  error(message: string, duration?: number) {
    return this.show(message, 'error', duration);
  }

  info(message: string, duration?: number) {
    return this.show(message, 'info', duration);
  }

  warning(message: string, duration?: number) {
    return this.show(message, 'warning', duration);
  }

  remove(id: string) {
    this.toasts.update((t) => t.filter((x) => x.id !== id));
  }

  clear() {
    this.toasts.set([]);
  }
}
