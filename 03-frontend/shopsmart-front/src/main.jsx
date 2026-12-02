import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { api } from './api';
import './style.css';

const clientFields = [
  { key: 'nom', label: 'Nom', required: true, maxLength: 100 },
  { key: 'prenom', label: 'Prénom', required: true, maxLength: 100 },
  { key: 'email', label: 'E-mail', type: 'email', required: true, maxLength: 150 },
  { key: 'telephone', label: 'Téléphone', type: 'tel', maxLength: 20 },
];

const productFields = [
  { key: 'reference', label: 'Référence', required: true, maxLength: 30 },
  { key: 'nom', label: 'Nom', required: true, maxLength: 150 },
  { key: 'description', label: 'Description', maxLength: 500 },
  { key: 'prix', label: 'Prix', type: 'number', required: true, min: '0.01', step: '0.01' },
  { key: 'stock', label: 'Stock', type: 'number', required: true, min: '0', step: '1' },
  { key: 'categorie', label: 'Catégorie', maxLength: 50 },
];

const montant = new Intl.NumberFormat('fr-TN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const statusLabels = {
  EN_ATTENTE: 'En attente', VALIDEE: 'Validée', EXPEDIEE: 'Expédiée', LIVREE: 'Livrée', ANNULEE: 'Annulée',
};
const tabs = [['clients', 'Clients'], ['produits', 'Produits'], ['commandes', 'Commandes']];

function Field({ field, value, onChange }) {
  const { key, label, type = 'text', ...constraints } = field;
  return <label>{label}
    <input type={type} value={value ?? ''} onChange={event => onChange(key, event.target.value)}
      {...constraints} />
  </label>;
}

function Crud({ resource, singular, items, fields, onAction, busy, children }) {
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState({});
  function reset() {
    setEditing(null);
    setForm({});
  }
  async function submit(event) {
    event.preventDefault();
    const body = Object.fromEntries(fields.map(({ key, type }) => [
      key, type === 'number' ? Number(form[key]) : form[key]?.trim() || null,
    ]));
    const path = editing === null ? `/${resource}` : `/${resource}/${editing}`;
    const method = editing === null ? 'POST' : 'PUT';
    if (await onAction(path, { method, body }, 'Enregistrement effectué.')) reset();
  }
  async function remove(item) {
    if (!window.confirm(`Supprimer « ${item.nom} » ?`)) return;
    if (await onAction(`/${resource}/${item.id}`, { method: 'DELETE' }, 'Suppression effectuée.')) {
      if (item.id === editing) reset();
    }
  }
  return <>
    <section className="panel">
      <h2>{editing === null ? 'Ajouter' : 'Modifier'} {singular}</h2>
      <form onSubmit={submit}>
        <div className="fields">{fields.map(field => <Field key={field.key} field={field}
          value={form[field.key]} onChange={(key, value) => setForm(current => ({ ...current, [key]: value }))} />)}</div>
        <div className="actions">
          <button disabled={busy}>{editing === null ? 'Ajouter' : 'Enregistrer'}</button>
          {editing !== null && <button type="button" className="secondary" onClick={reset} disabled={busy}>Annuler</button>}
        </div>
      </form>
    </section>
    <section className="panel">
      {children}
      <div className="table-wrap">
        <table>
          <thead><tr>{fields.map(field => <th key={field.key}>{field.label}</th>)}<th>Actions</th></tr></thead>
          <tbody>{items.map(item => <tr key={item.id}>
            {fields.map(({ key }) => <td key={key}>{key === 'prix' ? montant.format(item[key]) : item[key] ?? '—'}</td>)}
            <td><div className="row-actions">
              <button className="secondary" disabled={busy} onClick={() => { setEditing(item.id); setForm(item); }}
                aria-label={`Modifier ${item.nom}`}>Modifier</button>
              <button className="danger" aria-label={`Supprimer ${item.nom}`} disabled={busy}
                onClick={() => remove(item)}>Supprimer</button>
            </div></td>
          </tr>)}</tbody>
        </table>
      </div>
      {!items.length && <p>Aucun résultat.</p>}
    </section>
  </>;
}

function StatusForm({ order, busy, onAction }) {
  const [status, setStatus] = useState('');
  async function submit(event) {
    event.preventDefault();
    if (await onAction(`/commandes/${order.id}/statut`, { method: 'PATCH', body: { statut: status } },
      'Statut mis à jour.')) setStatus('');
  }
  return <form className="status-form" onSubmit={submit}>
    <label>Nouveau statut
      <select required value={status} onChange={event => setStatus(event.target.value)}>
        <option value="">Choisir le statut</option>
        {Object.entries(statusLabels).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
      </select>
    </label>
    <button className="secondary" disabled={busy || !status}>Mettre à jour</button>
  </form>;
}

function Orders({ clients, products, orders, onAction, busy }) {
  const [clientId, setClientId] = useState('');
  const [lines, setLines] = useState([{ key: 0, produitId: '', quantite: 1 }]);
  const [nextKey, setNextKey] = useState(1);
  function addLine() {
    setLines(current => [...current, { key: nextKey, produitId: '', quantite: 1 }]);
    setNextKey(current => current + 1);
  }
  function updateLine(key, field, value) {
    setLines(current => current.map(line => line.key === key ? { ...line, [field]: value } : line));
  }
  async function submit(event) {
    event.preventDefault();
    const body = {
      clientId: Number(clientId),
      lignes: lines.map(({ produitId, quantite }) => ({ produitId: Number(produitId), quantite: Number(quantite) })),
    };
    if (await onAction('/commandes', { method: 'POST', body }, 'Commande créée.')) {
      setClientId('');
      setLines([{ key: 0, produitId: '', quantite: 1 }]);
    }
  }
  return <>
    <section className="panel">
      <h2>Passer une commande</h2>
      <form onSubmit={submit}>
        <label>Client
          <select required value={clientId} onChange={event => setClientId(event.target.value)}>
            <option value="">Choisir un client</option>
            {clients.map(client => <option key={client.id} value={client.id}>{client.prenom} {client.nom}</option>)}
          </select>
        </label>
        {lines.map((line, index) => <div className="line" key={line.key}>
          <label>Produit {index + 1}
            <select required value={line.produitId} onChange={event => updateLine(line.key, 'produitId', event.target.value)}>
              <option value="">Choisir un produit</option>
              {products.map(product => <option key={product.id} value={product.id}>
                {product.nom} · stock {product.stock}
              </option>)}
            </select>
          </label>
          <label>Quantité
            <input required type="number" min="1" step="1" value={line.quantite}
              onChange={event => updateLine(line.key, 'quantite', event.target.value)} />
          </label>
          <button type="button" className="secondary" disabled={busy || lines.length === 1}
            onClick={() => setLines(current => current.filter(item => item.key !== line.key))}>Retirer</button>
        </div>)}
        <div className="actions">
          <button type="button" className="secondary" disabled={busy} onClick={addLine}>Ajouter une ligne</button>
          <button disabled={busy || !clients.length || !products.length}>Créer la commande</button>
        </div>
      </form>
    </section>
    <section className="panel">
      <h2>Historique des commandes</h2>
      {orders.length === 0 && <p>Aucune commande.</p>}
      {orders.map(order => <article className="order" key={order.id}>
        <div className="order-heading">
          <h3>#{order.id} · {order.clientNom}</h3>
          <span className="status">{statusLabels[order.statut]}</span>
        </div>
        <p><time dateTime={order.dateCommande}>{new Date(order.dateCommande).toLocaleString('fr-TN')}</time>
          {' · '}Total <strong>{montant.format(order.total)}</strong></p>
        <ul>{order.lignes.map((line, i) => <li key={i}>{line.quantite} × {line.produitNom}
          {' à '}{montant.format(line.prixUnitaire)} · {montant.format(line.sousTotal)}</li>)}</ul>
        <StatusForm order={order} busy={busy} onAction={onAction} />
      </article>)}
    </section>
  </>;
}

function App() {
  const [tab, setTab] = useState('clients');
  const [data, setData] = useState({ clients: [], produits: [], commandes: [] });
  const [category, setCategory] = useState('');
  const [apiStatus, setApiStatus] = useState('connexion…');
  const [feedback, setFeedback] = useState(null);
  const [busy, setBusy] = useState(false);

  async function refresh() {
    try {
      const [clients, produits, commandes] = await Promise.all(tabs.map(([resource]) => api(`/${resource}`)));
      setData({ clients, produits, commandes });
      setApiStatus('ok');
    } catch (error) {
      setApiStatus('indisponible');
      throw error;
    }
  }
  async function reload() {
    setBusy(true);
    setFeedback(null);
    try {
      await refresh();
    } catch (error) {
      setFeedback({ error: true, text: error.message });
    } finally {
      setBusy(false);
    }
  }
  useEffect(() => { void reload(); }, []);

  async function onAction(path, options, successText) {
    setBusy(true);
    setFeedback(null);
    try {
      await api(path, options);
    } catch (error) {
      setFeedback({ error: true, text: error.message });
      setBusy(false);
      return false;
    }
    try {
      await refresh();
      setFeedback({ text: successText });
    } catch {
      setFeedback({ text: `${successText} Actualisez les données pour afficher le résultat.` });
    } finally {
      setBusy(false);
    }
    return true;
  }

  const categories = Array.from(new Set(data.produits.map(product => product.categorie).filter(Boolean))).sort();
  const products = categories.includes(category) ? data.produits.filter(product => product.categorie === category) : data.produits;
  return <>
    <header>
      <div className="header-inner"><h1>ShopSmart</h1><span className="api-status" role="status">API : {apiStatus}</span></div>
    </header>
    <main>
      <div className="toolbar">
        <nav aria-label="Ressources">{tabs.map(([key, label]) => <button key={key} className={key === tab ? '' : 'secondary'}
          aria-pressed={key === tab} onClick={() => setTab(key)}>{label}</button>)}</nav>
        <button className="secondary" onClick={reload} disabled={busy}>Actualiser</button>
      </div>
      {feedback && <p className={feedback.error ? 'alert error' : 'alert'} role={feedback.error ? 'alert' : 'status'}>
        {feedback.text}</p>}
      {tab === 'clients' && <Crud key="clients" resource="clients" singular="un client" items={data.clients}
        fields={clientFields} busy={busy} onAction={onAction} />}
      {tab === 'produits' && <Crud key="produits" resource="produits" singular="un produit" items={products}
        fields={productFields} busy={busy} onAction={onAction}>
        <label className="filter">Catégorie
          <select value={categories.includes(category) ? category : ''} onChange={event => setCategory(event.target.value)}>
            <option value="">Toutes les catégories</option>
            {categories.map(value => <option key={value}>{value}</option>)}
          </select>
        </label>
      </Crud>}
      {tab === 'commandes' && <Orders clients={data.clients} products={data.produits} orders={data.commandes}
        onAction={onAction} busy={busy} />}
    </main>
  </>;
}

createRoot(document.getElementById('root')).render(<App />);
