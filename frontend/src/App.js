import React from 'react';
import { Link, Route, Routes } from 'react-router-dom';
import './App.css';

function Home() {
  return (
    <div className="home">
      <h2>Bem-vindo à Biblioteca Web</h2>
      <p>Cadastro de autores e livros.</p>
    </div>
  );
}

function App() {
  return (
    <div className="app">
      <header className="topo">
        <h1>
          <Link to="/">Biblioteca Web</Link>
        </h1>
      </header>
      <main className="conteudo">
        <Routes>
          <Route path="/" element={<Home />} />
        </Routes>
      </main>
    </div>
  );
}

export default App;
