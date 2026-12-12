import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';

function autenticar(role: 'ADMIN' | 'BIBLIOTECARIO'): void {
  localStorage.setItem('biblioteca.token', 'token-de-teste');
  localStorage.setItem(
    'biblioteca.usuario',
    JSON.stringify({
      id: 1,
      nome: 'Usuário de Teste',
      email: 'teste@example.com',
      role,
      ativo: true,
      criadoEm: null,
      atualizadoEm: null,
      versao: 0
    })
  );
}

function linksDeNavegacao(element: HTMLElement): string[] {
  return Array.from(element.querySelectorAll('nav a')).map((link) =>
    (link.textContent ?? '').trim()
  );
}

describe('App', () => {
  beforeEach(async () => {
    localStorage.clear();
    autenticar('BIBLIOTECARIO');
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])]
    }).compileComponents();
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should render the library navigation', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.brand')?.textContent).toContain('Biblioteca');
    const links = linksDeNavegacao(compiled);
    expect(links).toHaveLength(5);
    for (const label of ['Painel', 'Acervo', 'Leitores', 'Empréstimos', 'Multas']) {
      expect(links.some((link) => link.includes(label))).toBe(true);
    }
  });

  it('should show the users link only for administrators', async () => {
    TestBed.resetTestingModule();
    localStorage.clear();
    autenticar('ADMIN');
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])]
    }).compileComponents();

    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(linksDeNavegacao(compiled).some((link) => link.includes('Usuários'))).toBe(true);
  });
});
