import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import type { ModuloResumo } from '../api/tipos'
import { MedidorDeEmpregabilidade } from './MedidorDeEmpregabilidade'

function modulo(codigo: string, status: ModuloResumo['status']): ModuloResumo {
  return {
    codigo,
    ordem: 1,
    tipo: 'NORMAL',
    titulo: codigo,
    status,
    respondidos: 0,
    totalRegulares: 1,
    percentualAcerto: 0,
    bossLiberado: false,
  }
}

const LOGICA = ['N1-M01', 'N1-M02', 'N1-M03', 'N1-M04', 'N1-M05']

const TODOS_MAPEADOS = [
  ...LOGICA,
  'N1-M06', 'N1-M07', 'N1-M08', 'N1-M09',
  'N2-M01', 'N2-M02', 'N2-M03', 'N2-M04', 'N2-M05', 'N2-M06', 'N2-M07',
  'N2-M08', 'N2-M09', 'N2-M10', 'N2-M11',
  'N3-M01', 'N3-M02', 'N3-M03', 'N3-M04', 'N3-M05', 'N3-M06', 'N3-M07',
  'N3-M08', 'N3-M09', 'N3-M10',
  'N4-M08',
]

describe('MedidorDeEmpregabilidade', () => {
  it('trilha vazia: 0% coberto e progresso por habilidade', () => {
    render(<MedidorDeEmpregabilidade modulos={[]} />)

    expect(screen.getByText('0% coberto · 0 de 12 habilidades')).toBeInTheDocument()
    expect(screen.getByText('Lógica de programação')).toBeInTheDocument()
    expect(screen.getByText('0/5 módulos')).toBeInTheDocument()
  })

  it('módulo fora do mapeamento não conta', () => {
    render(<MedidorDeEmpregabilidade modulos={[modulo('N5-M01', 'CONCLUIDO')]} />)

    expect(screen.getByText('0% coberto · 0 de 12 habilidades')).toBeInTheDocument()
  })

  it('habilidade cobre quando todos os módulos estão concluídos', () => {
    render(<MedidorDeEmpregabilidade modulos={LOGICA.map((c) => modulo(c, 'CONCLUIDO'))} />)

    expect(screen.getByText('8% coberto · 1 de 12 habilidades')).toBeInTheDocument()
    expect(screen.queryByText('0/5 módulos')).not.toBeInTheDocument()
    // Arrays/strings/métodos, POO e REST/Spring têm 4 módulos cada — 3x "0/4".
    expect(screen.getAllByText('0/4 módulos')).toHaveLength(3)
  })

  it('habilidade parcial não cobre e mostra o quanto falta', () => {
    const parcial = LOGICA.map((codigo, indice) =>
      modulo(codigo, indice < 4 ? 'CONCLUIDO' : 'EM_ANDAMENTO'),
    )
    render(<MedidorDeEmpregabilidade modulos={parcial} />)

    expect(screen.getByText('0% coberto · 0 de 12 habilidades')).toBeInTheDocument()
    expect(screen.getByText('4/5 módulos')).toBeInTheDocument()
  })

  it('trilha completa: 100% coberto', () => {
    render(
      <MedidorDeEmpregabilidade modulos={TODOS_MAPEADOS.map((c) => modulo(c, 'CONCLUIDO'))} />,
    )

    expect(screen.getByText('100% coberto · 12 de 12 habilidades')).toBeInTheDocument()
    expect(screen.queryByText(/módulos/)).not.toBeInTheDocument()
  })
})
