import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import test from 'node:test'
import { CATEGORIAS_GASTO, codigoIconeValido, codigosIconeGasto, iconeDaCategoria } from '../src/lib/icones-gasto.ts'

test('oferece todos os códigos aceitos pelo backend', () => {
  const arquivo = new URL(
    '../../backend/src/main/java/com/bolsu/BolsuAPI/model/IconeGasto.java',
    import.meta.url,
  )
  const codigosBackend = Array.from(readFileSync(arquivo, 'utf8').matchAll(/^\s+([A-Z_]+)\("/gm), (item) => item[1])

  assert.ok(codigosIconeGasto.length >= 20)
  assert.deepEqual([...codigosIconeGasto].sort(), codigosBackend.sort())
})

test('reconhece ícones salvos e oferece alternativa para registros antigos', () => {
  assert.equal(codigoIconeValido('CARRO'), true)
  assert.equal(codigoIconeValido('toString'), false)
  assert.equal(codigoIconeValido(null), false)
  assert.equal(iconeDaCategoria('Transporte'), 'ONIBUS')
  assert.equal(iconeDaCategoria('Xerox'), 'IMPRESSAO')
  assert.equal(iconeDaCategoria(), 'GENERICO')
})

test('mostra na escolha manual as mesmas categorias que a IA pode sugerir', () => {
  const arquivo = new URL(
    '../../backend/src/main/java/com/bolsu/BolsuAPI/model/CategoriaGasto.java',
    import.meta.url,
  )
  const categoriasBackend = Array.from(readFileSync(arquivo, 'utf8').matchAll(/^\s+[A-Z_]+\("([^"]+)"/gm), (item) => item[1])

  assert.deepEqual(CATEGORIAS_GASTO.map(({ nome }) => nome), categoriasBackend)
})
