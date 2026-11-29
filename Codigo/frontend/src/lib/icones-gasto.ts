import {
  Beer, Bike, BookOpen, Bus, Car, Coffee, CreditCard, Droplet, Dumbbell, Film, Fuel,
  Gift, GraduationCap, Home, Hotel, Laptop, NotebookPen, Package, PartyPopper, PawPrint,
  Pill, Pizza, Plane, Printer, Receipt, Scissors, Shirt, ShoppingBasket, Smartphone,
  SquareParking, Stethoscope, TrainFront, Utensils, Wifi, Wrench, Zap, type LucideIcon,
} from 'lucide-react'

export const ICONES_GASTO = {
  REFEICAO: { nome: 'Refeição', Icone: Utensils },
  LANCHE: { nome: 'Lanche', Icone: Pizza },
  CAFE: { nome: 'Café e padaria', Icone: Coffee },
  MERCADO: { nome: 'Mercado', Icone: ShoppingBasket },
  DELIVERY: { nome: 'Delivery', Icone: Package },
  BEBIDA: { nome: 'Bebidas', Icone: Beer },
  ONIBUS: { nome: 'Ônibus', Icone: Bus },
  TREM: { nome: 'Trem e metrô', Icone: TrainFront },
  CARRO: { nome: 'Carro e táxi', Icone: Car },
  COMBUSTIVEL: { nome: 'Combustível', Icone: Fuel },
  ESTACIONAMENTO: { nome: 'Estacionamento', Icone: SquareParking },
  BICICLETA: { nome: 'Bicicleta', Icone: Bike },
  AVIAO: { nome: 'Passagem aérea', Icone: Plane },
  HOSPEDAGEM: { nome: 'Hospedagem', Icone: Hotel },
  MORADIA: { nome: 'Moradia', Icone: Home },
  ENERGIA: { nome: 'Energia', Icone: Zap },
  AGUA: { nome: 'Água e gás', Icone: Droplet },
  INTERNET: { nome: 'Internet e dados', Icone: Wifi },
  ASSINATURA: { nome: 'Assinaturas', Icone: Smartphone },
  IMPRESSAO: { nome: 'Impressões', Icone: Printer },
  LIVRO: { nome: 'Livros', Icone: BookOpen },
  PAPELARIA: { nome: 'Papelaria', Icone: NotebookPen },
  EDUCACAO: { nome: 'Educação', Icone: GraduationCap },
  FARMACIA: { nome: 'Farmácia', Icone: Pill },
  SAUDE: { nome: 'Saúde', Icone: Stethoscope },
  ESPORTE: { nome: 'Esportes', Icone: Dumbbell },
  ROUPA: { nome: 'Roupas e calçados', Icone: Shirt },
  CUIDADOS_PESSOAIS: { nome: 'Cuidados pessoais', Icone: Scissors },
  PET: { nome: 'Animais', Icone: PawPrint },
  PRESENTE: { nome: 'Presentes', Icone: Gift },
  CINEMA: { nome: 'Cinema e teatro', Icone: Film },
  EVENTO: { nome: 'Eventos', Icone: PartyPopper },
  ELETRONICO: { nome: 'Eletrônicos', Icone: Laptop },
  MANUTENCAO: { nome: 'Manutenção', Icone: Wrench },
  TAXA: { nome: 'Taxas', Icone: CreditCard },
  GENERICO: { nome: 'Outros gastos', Icone: Receipt },
} satisfies Record<string, { nome: string; Icone: LucideIcon }>

export type CodigoIconeGasto = keyof typeof ICONES_GASTO

export const codigosIconeGasto = Object.keys(ICONES_GASTO) as CodigoIconeGasto[]

export function codigoIconeValido(codigo: unknown): codigo is CodigoIconeGasto {
  return typeof codigo === 'string' && Object.hasOwn(ICONES_GASTO, codigo)
}

export const CATEGORIAS_GASTO = [
  { id: 1, nome: 'RU / Bandejão', cor: '#059669', fundo: '#d1fae5', codigo: 'REFEICAO', emoji: '🍽️' },
  { id: 2, nome: 'Lanches', cor: '#d97706', fundo: '#fef3c7', codigo: 'LANCHE', emoji: '🍕' },
  { id: 3, nome: 'Transporte', cor: '#2563eb', fundo: '#dbeafe', codigo: 'ONIBUS', emoji: '🚌' },
  { id: 4, nome: 'Rolês', cor: '#9333ea', fundo: '#f3e8ff', codigo: 'BEBIDA', emoji: '🍻' },
  { id: 5, nome: 'Xerox / Impressões', cor: '#475569', fundo: '#e2e8f0', codigo: 'IMPRESSAO', emoji: '🖨️' },
  { id: 6, nome: 'Materiais', cor: '#e11d48', fundo: '#ffe4e6', codigo: 'LIVRO', emoji: '📚' },
  { id: 7, nome: 'Assinaturas', cor: '#db2777', fundo: '#fce7f3', codigo: 'ASSINATURA', emoji: '🎧' },
  { id: 8, nome: 'Moradia', cor: '#4f46e5', fundo: '#e0e7ff', codigo: 'MORADIA', emoji: '🏠' },
  { id: 9, nome: 'Mercado', cor: '#4d7c0f', fundo: '#ecfccb', codigo: 'MERCADO', emoji: '🛒' },
  { id: 10, nome: 'Saúde', cor: '#b91c1c', fundo: '#fee2e2', codigo: 'SAUDE', emoji: '🩺' },
  { id: 11, nome: 'Educação', cor: '#6d28d9', fundo: '#ede9fe', codigo: 'EDUCACAO', emoji: '🎓' },
  { id: 12, nome: 'Cuidados pessoais', cor: '#0f766e', fundo: '#ccfbf1', codigo: 'CUIDADOS_PESSOAIS', emoji: '✂️' },
  { id: 13, nome: 'Roupas e calçados', cor: '#be185d', fundo: '#fce7f3', codigo: 'ROUPA', emoji: '👕' },
  { id: 14, nome: 'Pets', cor: '#92400e', fundo: '#ffedd5', codigo: 'PET', emoji: '🐾' },
  { id: 15, nome: 'Viagens', cor: '#0369a1', fundo: '#e0f2fe', codigo: 'AVIAO', emoji: '✈️' },
  { id: 16, nome: 'Outros', cor: '#52525b', fundo: '#f4f4f5', codigo: 'GENERICO', emoji: '🏷️' },
] satisfies Array<{ id: number; nome: string; cor: string; fundo: string; codigo: CodigoIconeGasto; emoji: string }>

export function iconeDaCategoria(categoria?: string): CodigoIconeGasto {
  if (categoria === 'Xerox') return 'IMPRESSAO'
  return CATEGORIAS_GASTO.find(({ nome }) => nome === categoria)?.codigo ?? 'GENERICO'
}
