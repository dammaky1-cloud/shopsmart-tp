const baseUrl = (import.meta.env.VITE_API_URL || 'http://localhost:8080/api').replace(/\/$/, '');

export async function api(path, { method = 'GET', body } = {}) {
  const response = await fetch(baseUrl + path, {
    method,
    ...(body === undefined ? {} : {
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    }),
  });

  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error([data?.message ?? `Erreur HTTP ${response.status}`, ...(data?.details ?? [])].join(' · '));
  }
  if (data === null) throw new Error('Réponse inattendue de l’API');
  return data;
}
