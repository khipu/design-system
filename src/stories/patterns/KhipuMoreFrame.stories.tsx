import type { Meta, StoryObj } from '@storybook/react';
import { KdsCard } from '../../components/core/KdsCard';
import { KdsButton } from '../../components/core/KdsButton';
import { KdsSecureFooter } from '../../components/domain/KdsSecureFooter';
import khipuMoreMark from '../../assets/images/khipu-more-mark.svg';

const meta: Meta = {
  title: 'Patterns/Khipu More Frame',
  tags: ['autodocs'],
  parameters: {
    layout: 'fullscreen',
    docs: {
      description: {
        component:
          'KTUF-554: "Marco común" de las pantallas de identidad/vinculación de Khipu More (login, ' +
          'vincula tu banco, confirma, resultado) — análogo a `Patterns/Layout` → `PaymentScreenLayout` ' +
          'para pantallas de pago, pero para este producto. Depende de KTUF-551 (`.kds-app-mark` debe ' +
          'existir) y usa los patrones CSS-only de KTUF-552 (`Patterns/CSS-only`) como piezas.',
      },
    },
  },
};

export default meta;
type Story = StoryObj;

// =============================================================================
// SHELL — estructura reutilizable
// =============================================================================

/**
 * Marco reutilizable de una pantalla de identidad/vinculación. Composición:
 *
 * ```
 * .kds-payment-stage
 *   > .kds-screen
 *       > .kds-card-elevated
 *           > .kds-app-mark (o .kds-app-pair)  — centrado arriba
 *           > .kds-heading                     — h1 + p, ver abajo
 *           > (contenido de la pantalla)        — alineado a la izquierda
 *           > .kds-btn-stack
 *       > .kds-secure-footer                   — hermano de la card, fuera de ella
 * ```
 *
 * Reemplaza el `.kds-brandbar` que usa hoy khipu-more-core (`LinkPages.document()`,
 * sibling de `.kds-screen` con solo el logo de Khipu) por `.kds-app-mark`/`.kds-app-pair`
 * **dentro** de la card, y agrega `.kds-secure-footer` (hoy no existe en khipu-more-core,
 * KTUF-552 punto 4). Ver la historia "Contrato HTML" más abajo para el mapeo exacto
 * contra el código real.
 */
const KhipuMoreShell = ({
  mark,
  children,
}: {
  /** `.kds-app-mark` (una marca) o `.kds-app-pair` (institución ⟷ app) — ver `Patterns/CSS-only` → AppMark. */
  mark: React.ReactNode;
  children: React.ReactNode;
}) => (
  <div className="kds-payment-stage" style={{ background: '#f5f5f5', minHeight: '100vh' }}>
    <style>{`
      /* spacing-2 entre cada "caja" directa de la card (mark, heading, btn-stack, ...);
         spacing-1 dentro de cada una (ver .kds-heading más abajo, en la propia historia).
         .kds-btn-stack ya trae margin-top: spacing-2 del DS real — se neutraliza acá
         porque el gap de este wrapper ya cubre esa separación (si no, quedaría doble). */
      .khipu-more-content-stack { display: flex; flex-direction: column; gap: var(--kds-spacing-2); }
      .khipu-more-content-stack > .kds-btn-stack { margin-top: 0; }
    `}</style>
    <main className="kds-screen active">
      <KdsCard>
        <div className="khipu-more-content-stack">
          <div style={{ display: 'flex', justifyContent: 'center' }}>{mark}</div>
          {children}
        </div>
      </KdsCard>
      <KdsSecureFooter />
    </main>
  </div>
);

/**
 * El marco vacío, con contenido de relleno, para ver la estructura sola. Las pantallas
 * concretas (`Examples/Khipu More Screens`, KTUF-555) la reutilizan con contenido real.
 */
export const Shell: Story = {
  name: 'Shell (marco vacío)',
  render: () => (
    <KhipuMoreShell
      mark={
        <div className="kds-app-mark">
          <img src={khipuMoreMark} alt="" />
        </div>
      }
    >
      <div className="kds-heading">
        <h1>Título de la pantalla</h1>
        <p>Mensaje de una línea que explica qué va a pasar.</p>
      </div>
      <div className="kds-btn-stack">
        <KdsButton fullWidth>Acción primaria</KdsButton>
      </div>
    </KhipuMoreShell>
  ),
};

/**
 * Variante con `.kds-app-pair` (institución ⟷ app) en vez de un solo `.kds-app-mark` —
 * para pantallas que piden autorizar la conexión entre ambos (vincula tu cuenta, confirma).
 */
export const ShellWithPair: Story = {
  name: 'Shell (con kds-app-pair)',
  render: () => (
    <KhipuMoreShell
      mark={
        <div className="kds-app-pair">
          <div className="kds-app-mark kds-app-mark--bank">
            <i className="material-symbols-outlined" aria-hidden="true">
              account_balance
            </i>
          </div>
          <i className="material-symbols-outlined" aria-hidden="true">
            sync_alt
          </i>
          <div className="kds-app-mark">
            <img src={khipuMoreMark} alt="" />
          </div>
        </div>
      }
    >
      <div className="kds-heading">
        <h1>Conecta tu banco</h1>
        <p>Te llevaremos al sitio de tu banco para que autorices la conexión con tu Asistente.</p>
      </div>
      <div className="kds-btn-stack">
        <KdsButton fullWidth>Conectar mi banco</KdsButton>
      </div>
    </KhipuMoreShell>
  ),
};

// =============================================================================
// CONTRATO HTML — mapeo contra khipu-more-core (LinkPages.java)
// =============================================================================

/**
 * Markup objetivo que `LinkPages.document()` (khipu-more-core) debería emitir, en vez del
 * `.kds-brandbar` + logo plano que emite hoy. Mismo contrato para el tema de Keycloak
 * (MCPK-214): un FreeMarker `.ftl` que arme el mismo HTML.
 *
 * Hoy (`LinkPages.document()`, sin `.kds-secure-footer`, marca fuera de la card):
 * ```html
 * <div class="kds-payment-stage">
 * <div class="kds-brandbar">{LOGO_SVG}</div>
 * <main class="kds-screen">
 * <article class="kds-card-elevated">
 * {card}
 * </article>
 * </main>
 * </div>
 * ```
 *
 * Objetivo (este patrón):
 * ```html
 * <div class="kds-payment-stage">
 * <main class="kds-screen active">
 * <article class="kds-card-elevated">
 * <div class="kds-khipu-more-stack"> <!-- gap: spacing-2 entre cada caja directa -->
 * <div style="display:flex;justify-content:center">
 * <div class="kds-app-mark"><img src="/moremark.svg" alt=""></div>
 * </div>
 * <div class="kds-heading"><h1>{title}</h1><p>{message}</p></div>
 * {card content — igual que hoy: kds-steps, kds-kv, kds-field, kds-alert, etc.}
 * <div class="kds-btn-stack">{form/button}</div>
 * </div>
 * </article>
 * <footer class="kds-secure-footer">…</footer>
 * </main>
 * </div>
 * ```
 *
 * Notas para quien lo implemente (KTUF-553):
 * - `.kds-heading` no es un patrón nuevo: agrupa el `<h1>`/`<p>` que `LinkPages.java` ya arma
 *   suelto dentro de cada `card` (p.ej. `connect()`, `confirm()`). Envolverlos no cambia su CSS.
 * - El resto del contenido de cada `card` (pasos numerados, `kds-kv`, `kds-field`, `kds-alert`,
 *   `kds-btn-stack`) no cambia — solo se agrega el mark arriba y el secure footer afuera.
 * - Spacing: `spacing-2` entre cada caja directa de `kds-khipu-more-stack` (mark, heading,
 *   pasos, alert, btn-stack); `spacing-1` entre los elementos dentro de una misma caja
 *   (`.kds-heading` h1/p, un paso de `.kds-steps`, un par de `.kds-kv`). `.kds-btn-stack` ya
 *   trae su propio `margin-top: spacing-2` (DS real) — si se envuelve en un contenedor con
 *   `gap`, hay que neutralizarlo (`margin-top: 0`) para no duplicar el espacio.
 * - Las pantallas de solo-estado (`page()`: éxito/error/pausa/límite) usan `.kds-status-block`
 *   en vez de `.kds-heading` + contenido — ver `Examples/Khipu More Screens` (KTUF-555).
 * - `.kds-status-block` de `LinkPages.java` usa modificadores BEM (`kds-status-block--warning`);
 *   el componente real del DS tematiza con `data-status` y usa `warn`, no `warning`
 *   (discrepancia ya trackeada en KTUF-552 punto 2 — no la repitas en código nuevo).
 * - Hallazgo nuevo, no trackeado aún en KTUF-552: `.kds-kv` de `kds-links.css` (khipu-more-core)
 *   tiene borde/padding/fondo (una caja), mientras que el `.kds-kv` real del DS es solo un grid
 *   inline sin caja. Son visualmente distintos aunque compartan nombre de clase — a decidir en
 *   KTUF-553 si se alinea a uno de los dos o se documenta la diferencia a propósito.
 *
 * @css .kds-payment-stage, .kds-screen, .kds-card-elevated, .kds-app-mark, .kds-app-pair, .kds-secure-footer, .kds-btn-stack
 */
export const HtmlContract: Story = {
  name: 'Contrato HTML (hoy vs. objetivo)',
  render: () => (
    <div style={{ padding: 16, maxWidth: 700 }}>
      <p>Ver el JSDoc de esta historia (pestaña &quot;Docs&quot;) para el contrato HTML completo.</p>
    </div>
  ),
};
