(() => {
  const key = 'cat-care-language';
  let preferred;
  try { preferred = localStorage.getItem(key); } catch {}
  if (location.pathname === '/cat-care/' && (preferred === 'pt-BR' || (!preferred && navigator.language.toLowerCase().startsWith('pt')))) {
    location.replace('/cat-care/pt-br/');
  }
  document.querySelectorAll('[data-language]').forEach(link => {
    link.addEventListener('click', () => {
      try { localStorage.setItem(key, link.dataset.language); } catch {}
    });
  });
})();
