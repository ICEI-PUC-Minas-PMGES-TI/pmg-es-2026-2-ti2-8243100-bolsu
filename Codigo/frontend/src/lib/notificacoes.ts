import { useQuery } from '@tanstack/react-query'
import { apiJson } from './api'

export type Notificacao = {
  id: string
  gastoId: string
  gastoNome: string
  remetenteNome: string
  criadaEm: string
  lida: boolean
  convitePendente: boolean
}

export function useNotificacoes() {
  return useQuery({
    queryKey: ['notificacoes'],
    queryFn: ({ signal }) => apiJson<Notificacao[]>('/api/notificacoes', { signal }),
    refetchInterval: 15_000,
    retry: false,
  })
}
