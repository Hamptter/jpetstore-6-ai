/* Separate AI image banner: does not block page rendering or affect search history. */
(function () {
  'use strict';
  var box = document.getElementById('JpetSideAiBanner');
  var message = document.getElementById('JpetSideAiStatus');
  var image = document.getElementById('JpetSideAiImage');
  var link = document.getElementById('JpetSideAiLink');
  if (!box || !message || !image || !link) return;
  // Keep the original return button above the artwork on desktop.
  // On narrow layouts, restore it to its original location in the main content.
  var backlink = document.querySelector('#JpetMainContent #BackLink');
  var slot = document.getElementById('JpetBackLinkSlot');
  var marker = null;
  if (backlink && slot && backlink.parentNode) {
    marker = document.createComment('Return link original position');
    backlink.parentNode.insertBefore(marker, backlink);
  }
  var desktopQuery = window.matchMedia ? window.matchMedia('(min-width: 1100px)') : null;
  function arrangeReturnLink() {
    if (!backlink || !slot || !marker) return;
    if (!desktopQuery || desktopQuery.matches) {
      if (backlink.parentNode !== slot) slot.appendChild(backlink);
    } else if (marker.parentNode && backlink.parentNode !== marker.parentNode) {
      marker.parentNode.insertBefore(backlink, marker.nextSibling);
    }
  }
  arrangeReturnLink();
  if (desktopQuery) {
    if (desktopQuery.addEventListener) desktopQuery.addEventListener('change', arrangeReturnLink);
    else if (desktopQuery.addListener) desktopQuery.addListener(arrangeReturnLink);
  }
  if (desktopQuery && !desktopQuery.matches) return;
  // The right artwork is invisible until a complete image is available.
  box.hidden = true;
  message.hidden = true;
  // Root context path is available without exposing an API key.
  var context = document.querySelector('link[href*="/css/jpetstore.css"]');
  var contextPath = context ? context.getAttribute('href').split('/css/jpetstore.css')[0] : '';
  var base = contextPath + '/api/side-banner';
  var displayedVersion = 0;
  var loadingVersion = 0;
  var polls = 0;
  function show(version, productId) {
    if (!productId) return;
    if (version <= displayedVersion || version === loadingVersion) return;
    loadingVersion = version;
    var preload = new Image();
    preload.onload = function () {
      // Swap only after the new artwork has fully loaded; no blank flash.
      image.src = preload.src;
      image.hidden = false;
      link.href = contextPath + "/catalog/viewProduct?productId=" + encodeURIComponent(productId);
      link.hidden = false;
      box.hidden = false;
      displayedVersion = version;
      loadingVersion = 0;
    };
    preload.onerror = function () { loadingVersion = 0; };
    preload.src = base + '/image?v=' + version;
  }
  function poll() {
    fetch(base + '/status', { credentials: 'same-origin', cache: 'no-store' })
      .then(function (response) {
        if (!response.ok) throw new Error('status request failed');
        return response.json();
      })
      .then(function (result) {
        var version = Number(result.version || 0);
        if (result.status === 'ready' && version > displayedVersion) show(version, result.productId);
        var busy = result.updating === 'true' || result.status === 'loading';
        message.hidden = !busy;
        if (busy) {
          box.hidden = false;
          message.textContent = 'Updating recommendation...';
          if (++polls < 150) window.setTimeout(poll, 1500);
          else message.hidden = true;
        } else if (result.status === 'failed' && !displayedVersion) {
          box.hidden = true;
        }
        // If the generation fails, retain the previous image; do not show an error.
      })
      .catch(function () { message.hidden = true; if (!displayedVersion) box.hidden = true; });
  }
  poll();
}());
