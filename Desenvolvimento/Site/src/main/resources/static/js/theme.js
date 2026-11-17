/*
 * SecureDesk — tema claro/escuro.
 * Carregado no <head> (sem defer) para aplicar o tema antes da primeira pintura e evitar o "flash" claro.
 * A preferência fica só no navegador (localStorage); sem escolha explícita, segue o tema do sistema.
 * Qualquer elemento com o atributo data-theme-toggle alterna o tema ao ser clicado.
 */
(function () {
  var CHAVE = 'securedesk-theme';
  var raiz = document.documentElement;

  function temaSalvo() {
    try {
      var valor = localStorage.getItem(CHAVE);
      return valor === 'dark' || valor === 'light' ? valor : null;
    } catch (e) {
      return null; // localStorage bloqueado (modo privado, política do navegador)
    }
  }

  function temaDoSistema() {
    return window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
  }

  function atualizarBotoes(tema) {
    var escuro = tema === 'dark';
    document.querySelectorAll('[data-theme-toggle]').forEach(function (botao) {
      var rotulo = escuro ? 'Ativar modo claro' : 'Ativar modo escuro';
      botao.setAttribute('aria-pressed', String(escuro));
      botao.setAttribute('aria-label', rotulo);
      botao.setAttribute('title', rotulo);
    });
  }

  function aplicar(tema) {
    raiz.setAttribute('data-theme', tema);
    atualizarBotoes(tema);
  }

  aplicar(temaSalvo() || temaDoSistema());

  document.addEventListener('DOMContentLoaded', function () {
    atualizarBotoes(raiz.getAttribute('data-theme'));
    document.querySelectorAll('[data-theme-toggle]').forEach(function (botao) {
      botao.addEventListener('click', function () {
        var novo = raiz.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
        try { localStorage.setItem(CHAVE, novo); } catch (e) { /* vale só para esta página */ }
        aplicar(novo);
      });
    });
  });

  // Sem escolha explícita, acompanha a troca de tema do sistema operacional.
  if (window.matchMedia) {
    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', function (evento) {
      if (!temaSalvo()) { aplicar(evento.matches ? 'dark' : 'light'); }
    });
  }
})();
