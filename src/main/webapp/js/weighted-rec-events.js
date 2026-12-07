/* Count deliberate product navigation, not page reloads or recommendations. */
(function () {
  'use strict';
  function token() {
    if (window.crypto && window.crypto.randomUUID) return window.crypto.randomUUID();
    if (!window.crypto || !window.crypto.getRandomValues) return '';
    var b = window.crypto.getRandomValues(new Uint8Array(16));
    b[6] = (b[6] & 15) | 64;
    b[8] = (b[8] & 63) | 128;
    var h = Array.from(b, function (n) { return n.toString(16).padStart(2, '0'); }).join('');
    return h.slice(0,8)+'-'+h.slice(8,12)+'-'+h.slice(12,16)+'-'+h.slice(16,20)+'-'+h.slice(20);
  }
  function mark(event) {
    if (!event.isTrusted || event.defaultPrevented || !event.target.closest) return;
    if (event.type === 'auxclick' && event.button !== 1) return;
    var link = event.target.closest('a[href]');
    if (!link || link.closest('#Footer, #JpetRightRail')) return;
    var url = new URL(link.href, location.href);
    if (url.origin !== location.origin || !url.pathname.endsWith('/catalog/viewProduct') || !url.searchParams.has('productId')) return;
    var id = token();
    if (!id) return;
    url.searchParams.set('recEvent', id);
    link.href = url.href;
  }
  document.addEventListener('click', mark);
  document.addEventListener('auxclick', mark);
}());
