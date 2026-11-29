import { useEffect, useState } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import { createFileRoute, useNavigate } from '@tanstack/react-router'
import { LoaderCircle } from 'lucide-react'
import { apiJson } from '../lib/api'
import {
  CATEGORIAS_GASTO, ICONES_GASTO, codigoIconeValido, type CodigoIconeGasto,
} from '../lib/icones-gasto'
import '@/styles.css'

export const Route = createFileRoute('/cadastro-gasto')({ component: CadastroGasto })

type Modo = 'gasto' | 'entrada'
type Categoria = (typeof CATEGORIAS_GASTO)[number]
type Sugestao = { titulo: string; categoria?: Categoria; icone?: CodigoIconeGasto }

function hoje() {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
}

function CadastroGasto() {
  const navigate = useNavigate()
  const cache = useQueryClient()
  const [modo, setModo] = useState<Modo>('gasto')
  const [pending, setPending] = useState(false)
  const [error, setError] = useState('')
  const [centavos, setCentavos] = useState(0)
  const [categoriaManual, setCategoriaManual] = useState<Categoria | null>(null)
  const [tituloGasto, setTituloGasto] = useState('')
  const [descricaoEntrada, setDescricaoEntrada] = useState('')
  const [sugestao, setSugestao] = useState<Sugestao | null>(null)

  const ehGasto = modo === 'gasto'
  const valor = centavos / 100
  const titulo = tituloGasto.trim()
  const sugestaoAtual = sugestao?.titulo === titulo ? sugestao : null
  const buscandoCategoria = ehGasto && titulo.length >= 3 && !sugestaoAtual
  const categoriaAutomatica = sugestaoAtual?.categoria
  const categoria = categoriaAutomatica ?? categoriaManual
  const podeRegistrar = valor > 0 && (!ehGasto || (!!categoria && !buscandoCategoria))
  const iconeEscolhido = sugestaoAtual?.icone ?? categoria?.codigo
  const IconeAtual = ICONES_GASTO[iconeEscolhido ?? 'GENERICO'].Icone

  useEffect(() => {
    if (!buscandoCategoria) return

    const controller = new AbortController()
    const atraso = window.setTimeout(async () => {
      try {
        const resposta = await apiJson<{ categoria: unknown; icone: unknown } | undefined>('/gastos/sugestao-categoria', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ titulo }),
          signal: AbortSignal.any([controller.signal, AbortSignal.timeout(7500)]),
        })
        if (controller.signal.aborted) return
        const categoria = CATEGORIAS_GASTO.find(({ nome }) => nome === resposta?.categoria)
        const icone = resposta?.icone
        setSugestao({ titulo, categoria, icone: categoria && codigoIconeValido(icone) ? icone : undefined })
      } catch {
        if (!controller.signal.aborted) setSugestao({ titulo })
      }
    }, 500)

    return () => {
      window.clearTimeout(atraso)
      controller.abort()
    }
  }, [buscandoCategoria, titulo])

  const valorTexto =
    centavos > 0
      ? valor.toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
      : ''

  // (máx. 8 dígitos)
  function aoDigitarValor(texto: string) {
    const digitos = texto.replace(/\D/g, '').slice(0, 8)
    setCentavos(Number(digitos))
  }

  async function registrar() {
    if (!podeRegistrar || pending) return
    setPending(true)
    setError('')
    try {
      const headers = { 'Content-Type': 'application/json' }
      if (ehGasto) {
        await apiJson('/gastos', {
          method: 'POST',
          headers,
          body: JSON.stringify({
            categoria: categoria?.nome,
            valor,
            descricao: titulo,
            icone: iconeEscolhido,
            data: hoje(),
          }),
        })
      } else {
        await apiJson('/entradas', {
          method: 'POST',
          headers,
          body: JSON.stringify({ descricao: descricaoEntrada.trim() || 'Entrada', valor, data: hoje() }),
        })
      }
      // Chaves que começam com 'gastos' (lista, resumo, orçamento) são atualizadas juntas.
      await cache.invalidateQueries({ queryKey: ['gastos'] })
      await navigate({ to: '/gastos' })
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível salvar.')
    } finally {
      setPending(false)
    }
  }

  return (
    <div className="mx-auto flex w-full max-w-xl flex-col gap-6 p-6 pb-28 pt-10 lg:max-w-6xl">
      <header>
        <h1 className="text-2xl font-bold tracking-tight text-foreground">
          {ehGasto ? 'Onde foi essa grana?' : 'De onde veio essa grana?'}
        </h1>
      </header>

      <div className="flex flex-col gap-6 lg:grid lg:grid-cols-[400px_1fr] lg:items-start lg:gap-8">
      <div className="flex flex-col gap-6">
      {/* Gasto / Entrada */}
      <div className="grid grid-cols-2 gap-1 rounded-2xl bg-muted p-1" role="tablist">
        {(['gasto', 'entrada'] as Modo[]).map((m) => (
          <button
            key={m}
            type="button"
            role="tab"
            aria-selected={modo === m}
            onClick={() => {
              setModo(m)
              setError('')
            }}
            className={`rounded-xl py-2.5 text-sm font-bold transition-all ${
              modo === m ? 'bg-card text-foreground shadow-sm' : 'text-muted-foreground'
            }`}
          >
            {m === 'gasto' ? 'Gasto' : 'Entrada'}
          </button>
        ))}
      </div>

      {/* Valor */}
      <label className="block cursor-text rounded-3xl border border-primary/20 bg-primary/10 px-4 py-8 text-center focus-within:border-primary">
        <span className="text-sm font-bold tracking-wide text-primary">
          {ehGasto ? 'VALOR DO GASTO' : 'VALOR DA ENTRADA'}
        </span>
        <div className="mt-3 flex items-center justify-center gap-2">
          <span className={`text-5xl font-extrabold ${valor > 0 ? 'text-primary' : 'text-primary/40'}`}>R$</span>
          <input
            autoFocus
            type="text"
            inputMode="numeric"
            aria-label={ehGasto ? 'Valor do gasto' : 'Valor da entrada'}
            placeholder="0,00"
            value={valorTexto}
            onChange={(e) => aoDigitarValor(e.target.value)}
            style={{ width: `${Math.max(valorTexto.length, 4)}ch` }}
            className="bg-transparent text-5xl font-extrabold text-primary caret-primary outline-none placeholder:text-primary/30"
          />
        </div>
      </label>

      </div>

      <div className="flex flex-col gap-6">
      <section>
        <label htmlFor="descricao-registro" className="mb-3 block text-lg font-bold text-foreground">
          {ehGasto ? 'Título do gasto (opcional)' : 'Descrição da entrada'}
        </label>
        <input
          id="descricao-registro"
          type="text"
          maxLength={200}
          value={ehGasto ? tituloGasto : descricaoEntrada}
          onChange={(e) => {
            if (ehGasto) {
              const novoTitulo = e.target.value
              if (novoTitulo.trim() !== titulo) {
                setSugestao(null)
                setCategoriaManual(null)
              }
              setTituloGasto(novoTitulo)
            } else {
              setDescricaoEntrada(e.target.value)
            }
          }}
          placeholder={ehGasto ? 'Ex. Uber para a faculdade' : 'Ex. Mesada, estágio, freela'}
          aria-describedby={ehGasto ? 'ajuda-categoria-gasto' : undefined}
          className="w-full rounded-2xl border border-border bg-card px-4 py-3.5 text-sm text-foreground outline-none focus:border-primary"
        />
        {ehGasto && (
          <p id="ajuda-categoria-gasto" className="mt-2 text-xs text-muted-foreground">
            A IA usa o título para escolher a categoria. Evite incluir dados pessoais.
          </p>
        )}
      </section>

      {/* Categorias (só para gasto) */}
      {ehGasto && (
        <section>
          <div role="status">
            {buscandoCategoria && (
              <div className="flex items-center gap-3 rounded-2xl border border-border bg-card px-4 py-4">
                <span className="flex size-10 shrink-0 items-center justify-center rounded-full bg-primary/10 text-primary">
                  <LoaderCircle size={22} className="motion-safe:animate-spin" aria-hidden="true" />
                </span>
                <p className="text-sm font-semibold text-foreground">A IA está escolhendo a categoria…</p>
              </div>
            )}
            {categoriaAutomatica && (
              <div className="flex items-center gap-3 rounded-2xl border border-border bg-card px-4 py-4">
                <span className="flex size-10 shrink-0 items-center justify-center rounded-full"
                  style={{ backgroundColor: categoriaAutomatica.fundo, color: categoriaAutomatica.cor }}>
                  <IconeAtual size={22} aria-hidden="true" />
                </span>
                <div>
                  <p className="text-xs text-muted-foreground">Categoria escolhida pela IA</p>
                  <p className="text-sm font-semibold text-foreground">{categoriaAutomatica.nome}</p>
                </div>
              </div>
            )}
            {sugestaoAtual && !categoriaAutomatica && (
              <p className="mb-2 text-sm text-muted-foreground">A IA não conseguiu escolher uma categoria.</p>
            )}
          </div>
          {!buscandoCategoria && !categoriaAutomatica && (
            <>
              <h2 className="mb-3 text-lg font-bold text-foreground">Com o que você gastou?</h2>
              <div className="grid grid-cols-4 gap-2.5">
                {CATEGORIAS_GASTO.map((opcao) => {
                  const { id, nome, cor, fundo, codigo } = opcao
                  const { Icone } = ICONES_GASTO[codigo]
                  const selecionada = id === categoriaManual?.id
                  return (
                    <button
                      key={id}
                      type="button"
                      onClick={() => setCategoriaManual(opcao)}
                      aria-pressed={selecionada}
                      className={`flex flex-col items-center gap-2 rounded-2xl border bg-card px-1 py-3 shadow-sm transition-all ${
                        selecionada ? 'border-primary ring-2 ring-primary' : 'border-border'
                      }`}
                    >
                      <span
                        className="flex h-11 w-11 items-center justify-center rounded-full"
                        style={{ backgroundColor: fundo, color: cor }}
                      >
                        <Icone size={20} aria-hidden="true" />
                      </span>
                      <span className="min-h-[28px] text-center text-[11px] font-bold leading-tight text-foreground">{nome}</span>
                    </button>
                  )
                })}
              </div>
            </>
          )}
        </section>
      )}

      {error && <p role="alert" className="text-sm font-semibold text-red-600">{error}</p>}

      <button
        type="button"
        onClick={registrar}
        disabled={!podeRegistrar || pending}
        className="w-full rounded-2xl bg-primary py-4 text-lg font-extrabold text-primary-foreground shadow-lg shadow-primary/30 transition-all active:scale-[0.98] disabled:cursor-not-allowed disabled:opacity-50"
      >
        {pending ? 'Salvando…' : ehGasto ? 'Registrar gasto' : 'Registrar entrada'}
      </button>
      </div>
      </div>
    </div>
  )
}
