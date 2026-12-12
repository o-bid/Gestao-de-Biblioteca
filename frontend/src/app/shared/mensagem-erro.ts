interface ProblemDetail {
  title?: string;
  detail?: string;
  fieldErrors?: Record<string, string>;
}

interface HttpErrorLike {
  error?: ProblemDetail | string;
  message?: string;
  status?: number;
}

export function mensagemErro(error: unknown, fallback: string): string {
  if (!error || typeof error !== 'object') return fallback;
  const httpError = error as HttpErrorLike;
  const body = httpError.error;

  if (body && typeof body === 'object') {
    const fieldErrors = body.fieldErrors
      ? Object.values(body.fieldErrors).filter(Boolean).join(' ')
      : '';
    if (fieldErrors) return fieldErrors;
    if (body.detail) return body.detail;
    if (body.title) return body.title;
  }

  if (typeof body === 'string' && body.trim()) return body;
  if (httpError.message && httpError.status === 0) {
    return 'Não foi possível conectar ao servidor. Verifique se o backend está em execução.';
  }
  return httpError.message || fallback;
}
