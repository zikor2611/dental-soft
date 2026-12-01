/* DentalSoft — coquille commune des maquettes.
   Injectée par JS pour garantir une barre de navigation STRICTEMENT identique
   d'un écran à l'autre (exigence 3.4 « navigation et cohérence de l'interface").
   Si ce fichier ne se charge pas, la coquille est vide : le rendu échoue visiblement. */
(function () {
  var KEY = document.body.getAttribute('data-nav') || '';

  var I = {
    dash: '<path d="M3 3h5v5H3zM10 3h5v5h-5zM3 10h5v5H3zM10 10h5v5h-5z"/>',
    cal:  '<path d="M3 4.5h12v11H3zM3 8h12M6.5 2.5v3M11.5 2.5v3" fill="none" stroke="currentColor" stroke-width="1.5"/>',
    user: '<circle cx="8" cy="5.5" r="2.8" fill="none" stroke="currentColor" stroke-width="1.5"/><path d="M2.8 15c0-3 2.3-4.8 5.2-4.8s5.2 1.8 5.2 4.8" fill="none" stroke="currentColor" stroke-width="1.5"/>',
    care: '<path d="M8 3v10M3 8h10" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"/>',
    bill: '<path d="M4 2.5h8v13l-2-1.2-2 1.2-2-1.2-2 1.2z" fill="none" stroke="currentColor" stroke-width="1.5"/><path d="M6.5 6h3M6.5 9h3" fill="none" stroke="currentColor" stroke-width="1.4"/>',
    cog:  '<circle cx="8" cy="8" r="2.6" fill="none" stroke="currentColor" stroke-width="1.5"/><path d="M8 1.6v2M8 12.4v2M1.6 8h2M12.4 8h2M3.5 3.5l1.4 1.4M11.1 11.1l1.4 1.4M12.5 3.5l-1.4 1.4M4.9 11.1l-1.4 1.4" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>'
  };
  function ico(n) {
    return '<svg class="ico" width="16" height="16" viewBox="0 0 16 16" fill="currentColor" aria-hidden="true">' + I[n] + '</svg>';
  }

  var GROUPS = [
    { title: 'Pilotage', items: [
      { k: 'dash', ico: 'dash', label: 'Tableau de bord', href: 'tableau-de-bord.html' },
      { k: 'rdv',  ico: 'cal',  label: 'Rendez-vous',     href: 'planning.html' }
    ]},
    { title: 'Dossiers', items: [
      { k: 'pat',  ico: 'user', label: 'Patients',      href: 'patients.html' },
      { k: 'con',  ico: 'care', label: 'Consultations', href: 'consultation.html' }
    ]},
    { title: 'Cabinet', items: [
      { k: 'fac',  ico: 'bill', label: 'Factures', href: 'facture.html', pill: '3' },
      { k: 'adm',  ico: 'cog',  label: 'Administration', href: 'tableau-de-bord.html' }
    ]}
  ];

  var nav = '';
  for (var g = 0; g < GROUPS.length; g++) {
    nav += '<div class="nav-group"><div class="nav-title">' + GROUPS[g].title + '</div>';
    for (var i = 0; i < GROUPS[g].items.length; i++) {
      var it = GROUPS[g].items[i];
      nav += '<a class="nav-item' + (it.k === KEY ? ' is-active' : '') + '" href="' + it.href + '">' +
             ico(it.ico) + '<span>' + it.label + '</span>' +
             (it.pill ? '<span class="pill">' + it.pill + '</span>' : '') + '</a>';
    }
    nav += '</div>';
  }

  var sidebar =
    '<aside class="sidebar">' +
      '<div class="brand">' +
        '<img src="assets/logo.svg" width="126" alt="DentalSoft" style="filter:brightness(0) invert(1)">' +
      '</div>' +
      nav +
      '<div class="sidebar-foot">' +
        '<div class="user-chip"><span class="avatar" id="mc-init">ML</span>' +
        '<span><b style="color:#fff;display:block;font-size:12.5px">Marie Lambert</b>Secrétaire</span></div>' +
      '</div>' +
    '</aside>';

  var topbar =
    '<header class="topbar">' +
      '<div class="crumb">DentalSoft &rsaquo; <b id="mc-crumb"></b></div>' +
      '<div class="search"><svg width="14" height="14" viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.6">' +
        '<circle cx="7" cy="7" r="4.6"/><path d="M10.5 10.5L14 14"/></svg>' +
        '<span>Rechercher un patient (nom, tél., CIN)</span></div>' +
      '<span class="badge b-emise" style="margin-left:4px">Rôle : Secrétaire</span>' +
    '</header>';

  var host = document.getElementById('shell');
  if (host) {
    host.className = 'shell';
    host.innerHTML = sidebar +
      '<div class="main">' + topbar + '<div class="content" id="mc-content"></div></div>';
    var crumb = document.getElementById('mc-crumb');
    if (crumb) crumb.textContent = document.body.getAttribute('data-crumb') || '';
    var content = document.getElementById('mc-content');
    var body = document.body;
    // déplace le contenu statique de la page dans la zone principale
    var src = document.getElementById('page');
    if (content && src) content.appendChild(src);
  }
})();
