(() => {
  const labelIndicator = (node) => {
    if (!(node instanceof Element)) return;
    if (node.matches("vaadin-connection-indicator")) {
      node.setAttribute("role", "region");
      node.setAttribute("aria-label", "Status koneksi");
      node.setAttribute("aria-live", "polite");
    }
    node.querySelectorAll("vaadin-connection-indicator").forEach(labelIndicator);
  };

  const observer = new MutationObserver((mutations) => {
    mutations.forEach((mutation) => mutation.addedNodes.forEach(labelIndicator));
  });
  observer.observe(document.documentElement, { childList: true, subtree: true });
  document.querySelectorAll("vaadin-connection-indicator").forEach(labelIndicator);
})();
