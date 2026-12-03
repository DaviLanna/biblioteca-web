import React from 'react';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import LivroForm from './LivroForm';
import { autorService, livroService } from '../services/api';

const ROUTER_FUTURE = { v7_startTransition: true, v7_relativeSplatPath: true };

jest.mock('../services/api', () => ({
  autorService: { listar: jest.fn() },
  livroService: {
    buscar: jest.fn(),
    criar: jest.fn(),
    atualizar: jest.fn(),
  },
}));

function renderizar(rota) {
  return render(
    <MemoryRouter initialEntries={[rota]} future={ROUTER_FUTURE}>
      <Routes>
        <Route path="/livros/novo" element={<LivroForm />} />
        <Route path="/livros/editar/:id" element={<LivroForm />} />
        <Route path="/livros" element={<div>Lista de livros</div>} />
      </Routes>
    </MemoryRouter>
  );
}

describe('LivroForm', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    autorService.listar.mockResolvedValue({
      data: [
        { id: 1, nome: 'Machado de Assis' },
        { id: 2, nome: 'Clarice Lispector' },
      ],
    });
  });

  it('preenche o <select> com os autores', async () => {
    renderizar('/livros/novo');

    expect(await screen.findByRole('option', { name: 'Machado de Assis' })).toBeInTheDocument();
    expect(screen.getByRole('option', { name: 'Clarice Lispector' })).toBeInTheDocument();
  });

  it('envia o autor só com o id ao criar um livro', async () => {
    livroService.criar.mockResolvedValue({ data: { id: 10 } });
    renderizar('/livros/novo');
    await screen.findByRole('option', { name: 'Machado de Assis' });

    fireEvent.change(screen.getByLabelText('Título *'), { target: { value: 'Dom Casmurro' } });
    fireEvent.change(screen.getByLabelText('Autor *'), { target: { value: '1' } });
    fireEvent.change(screen.getByLabelText('Ano de publicação'), { target: { value: '1899' } });
    fireEvent.click(screen.getByText('Salvar'));

    await waitFor(() =>
      expect(livroService.criar).toHaveBeenCalledWith({
        titulo: 'Dom Casmurro',
        isbn: null,
        anoPublicacao: 1899,
        genero: null,
        autor: { id: 1 },
      })
    );
    expect(await screen.findByText('Lista de livros')).toBeInTheDocument();
  });

  it('carrega o livro e o autor selecionado no modo edição', async () => {
    livroService.buscar.mockResolvedValue({
      data: { id: 5, titulo: 'A Hora da Estrela', anoPublicacao: 1977, autor: { id: 2, nome: 'Clarice Lispector' } },
    });
    renderizar('/livros/editar/5');

    expect(await screen.findByDisplayValue('A Hora da Estrela')).toBeInTheDocument();
    await waitFor(() => expect(screen.getByLabelText('Autor *')).toHaveValue('2'));
  });
});
