import { effect, Injectable, signal } from '@angular/core';

export type Theme = 'light' | 'dark' | 'system';

const STORAGE_KEY = 'biblioteca:theme';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly theme = signal<Theme>(this.load());

  constructor() {
    effect(() => {
      const resolved = this.resolve(this.theme());
      if (resolved === 'system') {
        document.documentElement.removeAttribute('data-theme');
      } else {
        document.documentElement.setAttribute('data-theme', resolved);
      }
    });
  }

  readonly current = this.theme.asReadonly();

  get(): Theme {
    return this.theme();
  }

  set(next: Theme) {
    this.theme.set(next);
    try {
      localStorage.setItem(STORAGE_KEY, next);
    } catch {
      // sem storage disponível
    }
  }

  toggle() {
    const cur = this.theme();
    const next: Theme = cur === 'light' ? 'dark' : cur === 'dark' ? 'system' : 'light';
    this.set(next);
  }

  private resolve(t: Theme): 'light' | 'dark' | 'system' {
    if (t !== 'system') {
      return t;
    }
    return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
  }

  private load(): Theme {
    try {
      const stored = localStorage.getItem(STORAGE_KEY);
      if (stored === 'light' || stored === 'dark' || stored === 'system') {
        return stored;
      }
    } catch {
      // sem storage disponível
    }
    return 'light';
  }
}
