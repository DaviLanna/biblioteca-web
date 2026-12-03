import React from 'react';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import AutorList from './AutorList';
import { autorService } from '../services/api';

const ROUTER_FUTURE = { v7_startTransition: true, v7_relativeSplatPath: true };

jest.mock('../services/api', () => ({
  autorService: {
    listar: jest.fn(),
    deletar: jest.fn(),
  },
}));

describe('AutorList', () => {
  it('mostra os autores retornados pela API', async () => {
    autorService.listar.mockResolvedValue({
      data: [
        { id: 1, nome: 'Machado de Assis', nacionalidade: 'Brasileira', dataNascimento: '1839-06-21' },
        { id: 2, nome: 'Clarice Lispector', nacionalidade: null, dataNascimento: null },
      ],
    });

    render(
      <MemoryRouter future={ROUTER_FUTURE}>
        <AutorList />
      </MemoryRouter>
    );

    expect(await screen.findByText('Machado de Assis')).toBeInTheDocument();
    expect(screen.getByText('Clarice Lispector')).toBeInTheDocument();
    expect(screen.getByText('21/06/1839')).toBeInTheDocument();
    expect(screen.getAllByText('Editar')).toHaveLength(2);
  });

  it('mostra mensagem quando não há autores', async () => {
    autorService.listar.mockResolvedValue({ data: [] });

    render(
      <MemoryRouter future={ROUTER_FUTURE}>
        <AutorList />
      </MemoryRouter>
    );

    expect(await screen.findByText('Nenhum autor cadastrado.')).toBeInTheDocument();
  });
});
