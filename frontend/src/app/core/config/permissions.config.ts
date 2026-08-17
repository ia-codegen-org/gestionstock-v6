// ─── AUTO-GÉNÉRÉ — ne pas modifier manuellement
// Source unique des permissions — miroir des @PreAuthorize backend

export const ENTITY_PERMISSIONS: Record<string, Record<string, string[]>> = {

  Formateur: {
    GET:     ['ADMIN', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  FormateurInterne: {
    GET:     ['ADMIN'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  FormateurExterne: {
    GET:     ['ADMIN'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Etudiant: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Formation: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN', 'FORMATEUR'],
    PUT:     ['ADMIN', 'FORMATEUR'],
    DELETE:  ['ADMIN', 'FORMATEUR'],
  },

  Session: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN', 'FORMATEUR'],
    PUT:     ['ADMIN', 'FORMATEUR'],
    DELETE:  ['ADMIN', 'FORMATEUR'],
  },

  Salle: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Batiment: {
    GET:     ['ADMIN', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Departement: {
    GET:     ['ADMIN', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Categorie: {
    GET:     ['ADMIN', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Inscription: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN', 'ETUDIANT'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Evaluation: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN', 'FORMATEUR'],
    PUT:     ['ADMIN', 'FORMATEUR'],
    DELETE:  ['ADMIN', 'FORMATEUR'],
  },

  Certificat: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Paiement: {
    GET:     ['ADMIN', 'ETUDIANT'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Facture: {
    GET:     ['ADMIN', 'ETUDIANT'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

};

// ─── Endpoints ManyToMany → ADMIN seulement
export const ASSIGN_PERMISSION = 'ADMIN';
