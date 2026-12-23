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
 * Ya implementado en khipu-more-core (MCPK-264): reemplazó el `.kds-brandbar` (sibling de
 * `.kds-screen`, solo el logo de Khipu, afuera de la card) por `.kds-app-mark`/`.kds-app-pair`
 * **dentro** de la card, y agregó `.kds-secure-footer`. Ver la historia "Contrato HTML" más
 * abajo para el mapeo exacto contra el código real.
 *
 * `.kds-heading` (h1 + p) usada en las historias de abajo NO es un patrón del DS: es una clase
 * propia de `kds-links-extra.css` (khipu-more-core), reutiliza tokens del DS pero con su propio
 * layout — el `<style>` de este shell incluye una copia de esa regla solo para que la preview de
 * Storybook se vea legible; no se extrae ni se publica.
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
      .kds-heading { display: flex; flex-direction: column; gap: var(--kds-spacing-1); text-align: center; }
      .kds-heading h1 { margin: 0; font-size: var(--kds-font-size-2xl); font-weight: var(--kds-font-weight-semibold); }
      .kds-heading p { margin: 0; font-size: var(--kds-font-size-sm); color: var(--kds-color-text-secondary); }
    `}</style>
    <main className="kds-screen active">
      <KdsCard>
        <div className="khipu-more-content-stack">
          <div style={{ display: 'flex', justifyContent: 'center' }}>{mark}</div>
          {children}
        </div>
      </KdsCard>
      <KdsSecureFooter>Conexión segura con</KdsSecureFooter>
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
        <h1>Vincula tu banco</h1>
        <p>Te llevaremos al sitio de tu banco para que autorices la vinculación con tu Asistente.</p>
      </div>
      <div className="kds-btn-stack">
        <KdsButton fullWidth>Vincular mi banco</KdsButton>
      </div>
    </KhipuMoreShell>
  ),
};

// =============================================================================
// CONTRATO HTML — mapeo contra khipu-more-core (LinkPages.java)
// =============================================================================

/**
 * Markup que `LinkPages.document()` (khipu-more-core) ya emite (MCPK-264), en vez del viejo
 * `.kds-brandbar` + logo plano. Mismo contrato para el tema de Keycloak (MCPK-214, pendiente):
 * un FreeMarker `.ftl` que arme el mismo HTML.
 *
 * Antes (MCPK-263 y versiones previas, sin `.kds-secure-footer`, marca fuera de la card):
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
 * Implementado (este patrón, MCPK-264):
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
 * - Las pantallas de solo-estado (`page()`: éxito/error/pausa/límite) ya no usan `.kds-status-block`
 *   (implementado en MCPK-264): el badge de tono se superpone a la esquina del mismo mark de arriba
 *   (`.kds-app-status--{tono}`, uno de `success`/`warning`/`error`/`info`) y el `.kds-heading` sigue
 *   debajo, igual que en cualquier otra pantalla — ver `Examples/Khipu More Screens` (KTUF-555).
 * - Resuelto (KTUF-563): la caja de `.kds-kv` no es CSS propio de khipu-more-core — usa el
 *   modificador real del DS, `.kds-kv--boxed` (más `.kds-kv-value--icon` para la fila con el
 *   logo del banco), igual que en `Examples/Khipu More Screens` → `Confirm`.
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
