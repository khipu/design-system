import type { Meta, StoryObj } from '@storybook/react';
import { Fragment } from 'react';
import { KdsButton } from '../../components/core/KdsButton';
import { KdsAlert } from '../../components/core/KdsAlert';
import { KdsSecureFooter } from '../../components/domain/KdsSecureFooter';
import khipuMoreMark from '../../assets/images/khipu-more-mark.svg';

/**
 * Pantallas concretas de Khipu More (artifact MCPK-136/137), análogo a los grupos
 * `Examples/Khenshin Result Screens`, `Examples/Payment Flow React` y `Examples/Terminal
 * Screens` que ya existen para otros productos.
 *
 * Composición: ver `Patterns/Khipu More Frame` (KTUF-554) para el marco reutilizable
 * (`KhipuMoreShell` aquí abajo es una copia local, mismo patrón que `ResultShell` en
 * `Examples/Khenshin Result Screens` — estas historias no importan la de patterns, cada
 * grupo de examples es autocontenido).
 *
 * Textos y nombres de método citados entre paréntesis (`connect()`, `confirm()`, `page()`)
 * son los reales de `LinkPages.java` en khipu-more-core — esto es lo que ese código debería
 * portar 1:1 (KTUF-553), no una interpretación nueva del diseño.
 */
const meta: Meta = {
  title: 'Examples/Khipu More Screens',
  tags: ['autodocs'],
  parameters: {
    layout: 'fullscreen',
    docs: {
      description: {
        component:
          'Pantallas de identidad/vinculación de Khipu More: vincula tu banco, confirma, ' +
          'banco vinculado, cancelado y error. Textos idénticos a los de producción ' +
          '(LinkPages.java, khipu-more-core).',
      },
    },
  },
};

export default meta;
type Story = StoryObj;

// =============================================================================
// SHARED SHELL — ver Patterns/Khipu More Frame (KTUF-554) para el contrato completo
// =============================================================================

/**
 * `.kds-heading`, `.kds-steps`, `.kds-caption` y la variante "en caja" de `.kds-kv` usadas en
 * estas historias NO son patrones del DS: son clases propias de `kds-links.css`
 * (khipu-more-core), que reutiliza tokens del DS pero inventó su propio layout para estos
 * componentes (el DS no los tiene — `.kds-kv` del DS existe pero es un grid simple sin caja,
 * ver la nota en Patterns/Khipu More Frame). Este `<style>` es solo para que la preview de
 * Storybook se vea legible; no se extrae ni se publica. Si KTUF-553 decide migrar alguna de
 * estas a un patrón real del DS, este bloque se reemplaza por esa clase.
 */
const DemoOnlyStyles = () => (
  <style>{`
    /* spacing-2 entre cada caja directa de la card (mark, heading, pasos, kv, alert,
       btn-stack); spacing-1 entre los elementos dentro de una misma caja. */
    .khipu-more-content-stack { display: flex; flex-direction: column; gap: var(--kds-spacing-2); }
    /* .kds-btn-stack ya trae su propio margin-top: spacing-2 (DS real) — se neutraliza
       para no duplicar el espacio que ya da el gap de este wrapper. */
    .khipu-more-content-stack > .kds-btn-stack { margin-top: 0; }
    .kds-heading { display: flex; flex-direction: column; gap: var(--kds-spacing-1); text-align: center; }
    .kds-heading h1 { margin: 0; font-size: var(--kds-font-size-2xl); font-weight: var(--kds-font-weight-semibold); }
    .kds-heading p { margin: 0; font-size: var(--kds-font-size-sm); color: var(--kds-color-text-secondary); }
    .kds-steps { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; gap: var(--kds-spacing-1); }
    .kds-steps li { display: flex; align-items: center; gap: var(--kds-spacing-1); font-size: var(--kds-font-size-sm); }
    .kds-steps .n { width: 24px; height: 24px; flex: none; border-radius: var(--kds-radius-full); background: var(--kds-color-primary-faint); color: var(--kds-color-primary-main); font-size: var(--kds-font-size-xs); font-weight: var(--kds-font-weight-bold); display: grid; place-items: center; }
    .kds-caption { margin: 0; font-size: var(--kds-font-size-xs); color: var(--kds-color-text-secondary); text-align: center; }
    /* row-gap: spacing-1 entre pares dt/dd — el .kds-kv real del DS no lo fija (queda en 0);
       acá se agrega porque son elementos de la misma caja. */
    .kds-kv { border: 1px solid var(--kds-color-border-default); border-radius: var(--kds-radius-md); padding: var(--kds-spacing-2); row-gap: var(--kds-spacing-1); }
  `}</style>
);

const KhipuMoreShell = ({ mark, children }: { mark: React.ReactNode; children: React.ReactNode }) => (
  <div className="kds-payment-stage" style={{ background: '#f5f5f5', minHeight: '100vh' }}>
    <DemoOnlyStyles />
    <main className="kds-screen active">
      <div className="kds-card-elevated">
        <div className="khipu-more-content-stack">
          <div style={{ display: 'flex', justifyContent: 'center' }}>{mark}</div>
          {children}
        </div>
      </div>
      <KdsSecureFooter />
    </main>
  </div>
);

const AppMark = () => (
  <div className="kds-app-mark">
    <img src={khipuMoreMark} alt="" />
  </div>
);

/** `.kds-app-status--{tone}` superpuesto al mark — reemplaza a `KdsStatusBlock` en estas
 * pantallas de resultado (KTUF-551: "en reemplazo del patrón actual de KdsStatusBlock").
 * Punto todavía abierto en KTUF-551 (reemplaza vs. convive) — estas historias proponen
 * "reemplaza" para las pantallas de identidad/vinculación específicamente; no cambia cómo
 * se usa KdsStatusBlock en otros productos (ver Examples/Khenshin Result Screens). */
const AppMarkWithStatus = ({ tone, icon }: { tone: 'success' | 'warning' | 'error' | 'info'; icon: string }) => (
  <div className="kds-app-mark">
    <img src={khipuMoreMark} alt="" />
    <span className={`kds-app-status kds-app-status--${tone}`}>
      <i className="material-symbols-outlined" aria-hidden="true">
        {icon}
      </i>
    </span>
  </div>
);

const BankAppPair = () => (
  <div className="kds-app-pair">
    <div className="kds-app-mark kds-app-mark--bank">
      <i className="material-symbols-outlined" aria-hidden="true">
        account_balance
      </i>
    </div>
    <i className="material-symbols-outlined" aria-hidden="true">
      sync_alt
    </i>
    <AppMark />
  </div>
);

const Steps = ({ items }: { items: string[] }) => (
  <ol className="kds-steps">
    {items.map((item, i) => (
      <li key={item}>
        <span className="n">{i + 1}</span>
        {item}
      </li>
    ))}
  </ol>
);

const KeyValue = ({ rows }: { rows: { label: string; value: React.ReactNode }[] }) => (
  <dl className="kds-kv">
    {rows.map((row) => (
      <Fragment key={row.label}>
        <dt>{row.label}</dt>
        <dd>{row.value}</dd>
      </Fragment>
    ))}
  </dl>
);

// =============================================================================
// VINCULA TU BANCO (connect(), screen 2)
// =============================================================================

/**
 * Pantalla de un enlace usable de banco. Botón único, sin JavaScript salvo deshabilitarse
 * al enviar (MCPK-172).
 *
 * @component khipu-more-core `LinkPages.connect(linkId, formToken)`
 */
export const ConnectBank: Story = {
  name: 'Vincula tu banco',
  render: () => (
    <KhipuMoreShell mark={<BankAppPair />}>
      <div className="kds-heading">
        <h1>Conecta tu banco</h1>
        <p>Te llevaremos al sitio de tu banco para que autorices la conexión con tu Asistente.</p>
      </div>
      <Steps
        items={['Confirmas que eres tú en Khipu More', 'Autorizas el acceso en tu banco', 'Vuelves a tu Asistente']}
      />
      <KdsAlert severity="info" inline>
        Este enlace sirve una sola vez. Si lo cierras, pide uno nuevo a tu Asistente.
      </KdsAlert>
      <div className="kds-btn-stack">
        <KdsButton fullWidth>Conectar mi banco</KdsButton>
      </div>
    </KhipuMoreShell>
  ),
};

/**
 * Variante de `ConnectBank` para una Source vinculada con API key (khipu.com, MCPK-176):
 * sin banco ni redirección, habla de la cuenta y de su API key.
 *
 * @component khipu-more-core `LinkPages.connect(linkId, formToken, apiKey=true)`
 */
export const ConnectApiKey: Story = {
  name: 'Vincula tu cuenta Khipu (API key)',
  render: () => (
    <KhipuMoreShell mark={<AppMark />}>
      <div className="kds-heading">
        <h1>Conecta tu cuenta Khipu</h1>
        <p>Vas a conectar tu cuenta khipu.com con tu Asistente usando su API key.</p>
      </div>
      <Steps items={['Confirmas que eres tú en Khipu More', 'Ingresas tu API key de khipu.com', 'Vuelves a tu Asistente']} />
      <KdsAlert severity="info" inline>
        Este enlace sirve una sola vez. Si lo cierras, pide uno nuevo a tu Asistente.
      </KdsAlert>
      <div className="kds-btn-stack">
        <KdsButton fullWidth>Conectar mi cuenta Khipu</KdsButton>
      </div>
    </KhipuMoreShell>
  ),
};

// =============================================================================
// CONFIRMA (confirm(), screen 3)
// =============================================================================

/**
 * La cuenta ya se verificó; se confirman los datos antes de ir al banco.
 *
 * @component khipu-more-core `LinkPages.confirm(linkId, formToken, bankName, maskedEmail)`
 */
export const Confirm: Story = {
  name: 'Confirma que eres tú',
  render: () => (
    <KhipuMoreShell mark={<BankAppPair />}>
      <div className="kds-heading">
        <h1>Confirma que eres tú</h1>
        <p>Revisa que estos datos sean correctos antes de ir a tu banco.</p>
      </div>
      <KeyValue
        rows={[
          { label: 'Banco', value: 'Banco Security' },
          { label: 'Tu cuenta', value: 'ana***@correo.cl' },
        ]}
      />
      <KdsAlert severity="warning" inline>
        Conecta un banco a la vez: si tienes abierta otra ventana para conectar un banco, ciérrala antes de
        continuar.
      </KdsAlert>
      <div className="kds-btn-stack">
        <KdsButton fullWidth>Continuar a mi banco</KdsButton>
        <KdsButton variant="outlined" fullWidth>
          No es mi cuenta
        </KdsButton>
      </div>
      <p className="kds-caption">Por seguridad, no recargues ni vuelvas atrás en esta página.</p>
    </KhipuMoreShell>
  ),
};

// =============================================================================
// BANCO VINCULADO (propuesto — no existe hoy en LinkPages.java)
// =============================================================================

/**
 * Éxito de la vinculación. **No existe hoy en `LinkPages.java`**: ninguno de sus métodos
 * llama a `page(..., Tone.SUCCESS, ...)` — tras `confirm()` el flujo redirige al banco y,
 * de vuelta, a `OAuthCallbackController` (fuera de `LinkPages`). Esta historia documenta
 * cómo debería verse si/cuando se agregue (propuesta del artifact MCPK-136/137): el badge
 * de estado va superpuesto al mark (`.kds-app-status--success`), no en un `KdsStatusBlock`
 * aparte — ver la nota de `AppMarkWithStatus` arriba.
 */
export const Linked: Story = {
  name: 'Banco vinculado (propuesto, no implementado aún)',
  render: () => (
    <KhipuMoreShell mark={<AppMarkWithStatus tone="success" icon="check" />}>
      <div className="kds-heading">
        <h1>Banco vinculado</h1>
        <p>Ya conectamos tu banco con tu Asistente. Ya puedes cerrar esta pestaña.</p>
      </div>
    </KhipuMoreShell>
  ),
};

// =============================================================================
// CANCELADO (identityFailed(cancelled=true))
// =============================================================================

/**
 * La persona canceló la verificación de identidad en el realm.
 *
 * @component khipu-more-core `LinkPages.identityFailed(cancelled=true)`
 */
export const Cancelled: Story = {
  name: 'Cancelado',
  render: () => (
    <KhipuMoreShell mark={<AppMarkWithStatus tone="warning" icon="close" />}>
      <div className="kds-heading">
        <h1>Cancelaste la verificación</h1>
        <p>No conectamos tu banco. Si fue un error, pide un enlace nuevo a tu Asistente y vuelve a intentarlo.</p>
      </div>
      <p className="kds-caption">Ya puedes cerrar esta pestaña.</p>
    </KhipuMoreShell>
  ),
};

// =============================================================================
// ERROR GENÉRICO (internalError())
// =============================================================================

/**
 * Error genérico, sin detalles (nunca se exponen internals al usuario).
 *
 * @component khipu-more-core `LinkPages.internalError()`
 */
export const GenericError: Story = {
  name: 'Error',
  render: () => (
    <KhipuMoreShell mark={<AppMarkWithStatus tone="error" icon="error" />}>
      <div className="kds-heading">
        <h1>Algo salió mal</h1>
        <p>
          No es tu culpa. Pide un enlace nuevo a tu Asistente; si se repite, escríbenos a soporte@khipu.com.
        </p>
      </div>
      <p className="kds-caption">Ya puedes cerrar esta pestaña.</p>
    </KhipuMoreShell>
  ),
};

// =============================================================================
// ENLACE VENCIDO (linkGone())
// =============================================================================

/**
 * El enlace ya se abrió o venció.
 *
 * @component khipu-more-core `LinkPages.linkGone()`
 */
export const LinkExpired: Story = {
  name: 'Enlace vencido',
  render: () => (
    <KhipuMoreShell mark={<AppMarkWithStatus tone="warning" icon="link_off" />}>
      <div className="kds-heading">
        <h1>Este enlace ya no sirve</h1>
        <p>Puede que ya lo hayas abierto o que haya vencido. Pide uno nuevo a tu Asistente.</p>
      </div>
      <p className="kds-caption">Ya puedes cerrar esta pestaña.</p>
    </KhipuMoreShell>
  ),
};
