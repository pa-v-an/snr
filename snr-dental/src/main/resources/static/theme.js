// Runs before the page is drawn, so there is no light/dark flash.
(function () {
  var t = 'light';
  try { t = localStorage.getItem('theme') === 'dark' ? 'dark' : 'light'; } catch (e) { }
  document.documentElement.dataset.theme = t;
  document.documentElement.classList.add('js');
})();
