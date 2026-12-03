/*
 * ============================================================
 *  TEXTOS DE LA PORTADA EN DOS IDIOMAS
 * ============================================================
 *  Los docs (Starlight) traen su propio sistema de idiomas.
 *  La portada es una página nuestra, así que manejamos los textos aquí:
 *  un diccionario por idioma con las MISMAS claves.
 *
 *  "satisfies" (TypeScript): verifica que ES tenga exactamente las
 *  mismas claves que EN. Si agregas un texto en inglés y olvidas
 *  traducirlo, TypeScript marca error. Imposible dejar huecos.
 * ============================================================
 */

export const LANGUAGES = {
    en: 'English',
    es: 'Español',
} as const;

// keyof typeof LANGUAGES = 'en' | 'es'
export type Lang = keyof typeof LANGUAGES;

const en = {
    'meta.title': 'ZeroTrust Auth — Every request, verified',
    'meta.description':
        'Open-source authentication and authorization platform built on real Zero Trust: identity, context and behavior are verified on every request.',

    'nav.features': 'Features',
    'nav.how': 'How it works',
    'nav.security': 'Security',
    'nav.docs': 'Docs',
    'nav.language': 'Language',
} as const;

// Record<keyof typeof en, string>: ES debe tener TODAS las claves de EN
const es = {
    'meta.title': 'ZeroTrust Auth — Cada petición, verificada',
    'meta.description':
        'Plataforma open source de autenticación y autorización con Zero Trust real: identidad, contexto y comportamiento se verifican en cada petición.',

    'nav.features': 'Características',
    'nav.how': 'Cómo funciona',
    'nav.security': 'Seguridad',
    'nav.docs': 'Docs',
    'nav.language': 'Idioma',
} satisfies Record<keyof typeof en, string>;

const dictionaries = { en, es };

/**
 * Devuelve una función t('clave') para el idioma pedido.
 * Uso en un componente:  const t = useTranslations('es');  t('nav.docs')
 */
export function useTranslations(lang: Lang) {
    return (key: keyof typeof en): string => dictionaries[lang][key];
}

/** Rutas de cada idioma: la portada y los docs */
export const ROUTES: Record<Lang, { home: string; docs: string }> = {
    en: { home: '/', docs: '/docs/' },
    es: { home: '/es/', docs: '/es/docs/' },
};

export const GITHUB_URL = 'https://github.com/zhunio2003/zero-trust-auth';

/**
 * Link a una página de los docs en el idioma pedido.
 * docsLink('es', 'reference/api') → '/es/docs/reference/api/'
 * docsLink('en')                  → '/docs/'
 */
export function docsLink(lang: Lang, page = ''): string {
    return page ? `${ROUTES[lang].docs}${page}/` : ROUTES[lang].docs;
}
