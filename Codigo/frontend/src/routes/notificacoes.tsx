import { createFileRoute, Link } from '@tanstack/react-router'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { Bell } from 'lucide-react'
import { apiJson } from '../lib/api'
import { useNotificacoes } from '../lib/notificacoes'

export const Route = createFileRoute('/notificacoes')({ component: Notificacoes })

function Notificacoes() {
  const consulta = useNotificacoes()
  const cache = useQueryClient()
  const leitura = useMutation({
    mutationFn: (id: string) => apiJson<void>(`/api/notificacoes/${encodeURIComponent(id)}/lida`, { method: 'PATCH' }),
    onSuccess: () => cache.invalidateQueries({ queryKey: ['notificacoes'] }),
  })
  return <main className="mx-auto max-w-3xl space-y-5 p-5 lg:p-10">
    <h1 className="flex items-center gap-2 text-2xl font-bold"><Bell /> Notificações</h1>
    <p className="text-sm text-neutral-500">Lembretes de pagamentos pendentes nos seus gastos compartilhados.</p>
    {consulta.isPending && <p role="status">Carregando notificações…</p>}
    {consulta.isError && <div role="alert"><p>{consulta.error.message}</p><button className="mt-2 underline" onClick={() => consulta.refetch()}>Tentar novamente</button></div>}
    {leitura.isError && <p role="alert" className="text-red-600">{leitura.error.message}</p>}
    {consulta.isSuccess && consulta.data.length === 0 && <p className="rounded-2xl border border-neutral-200 p-6">Nenhum lembrete de pagamento pendente.</p>}
    <ul className="space-y-3">{consulta.data?.map(item => <li key={item.id} className={`rounded-2xl border p-5 ${item.lida ? 'border-neutral-200' : 'border-emerald-300 bg-emerald-50'}`}>
      <div className="flex items-start justify-between gap-3"><h2 className="font-semibold">{item.gastoNome}</h2>{!item.lida && <span className="text-xs font-semibold text-emerald-700">Nova</span>}</div>
      <p className="mt-2 text-sm">{item.remetenteNome} enviou um lembrete: você tem um pagamento pendente nesta divisão.</p>
      {item.convitePendente && <p className="mt-2 text-sm text-amber-800">Aceite o convite antes de confirmar sua cota como paga.</p>}
      <time className="mt-2 block text-xs text-neutral-500" dateTime={item.criadaEm}>{new Date(item.criadaEm).toLocaleString('pt-BR')}</time>
      <div className="mt-4 flex flex-wrap items-center gap-4">
        <Link to="/gastos_compartilhados" search={{ gasto: item.gastoId }} className="rounded-xl bg-emerald-600 px-4 py-2 text-sm font-semibold text-white">Ver gasto e confirmar pagamento</Link>
        {!item.lida && <button disabled={leitura.isPending} onClick={() => leitura.mutate(item.id)} className="text-sm underline disabled:opacity-50">Marcar como lida</button>}
      </div>
    </li>)}</ul>
  </main>
}
