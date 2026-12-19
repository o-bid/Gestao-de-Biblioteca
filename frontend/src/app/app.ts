import { Component, inject, computed } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth/auth.service';
import { ThemeService } from './core/ui/theme.service';
import { ToastComponent } from './shared/ui/toast/toast.component';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, ToastComponent],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  readonly auth = inject(AuthService);
  readonly theme = inject(ThemeService);

  protected readonly themeIcon = computed(() => {
    const t = this.theme.current();
    return t === 'dark' ? '🌙' : t === 'light' ? '☀️' : '🔆';
  });

  protected readonly themeTitle = computed(() => {
    const t = this.theme.current();
    return t === 'dark' ? 'Tema claro' : t === 'light' ? 'Tema escuro' : 'Usar tema do sistema';
  });
}
