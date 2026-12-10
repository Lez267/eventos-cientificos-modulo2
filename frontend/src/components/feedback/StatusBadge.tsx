import {
  CheckCircle2,
  Clock,
  Lock,
  Send,
  XCircle,
  Ban,
} from 'lucide-react';

interface StatusBadgeProps {
  estado: string;
}

/**
 * Etiqueta de estado (Manual §7.1): nunca transmite estado solo con color;
 * siempre combina texto + color + icono.
 */
export function StatusBadge({ estado }: StatusBadgeProps) {
  const normalizado = estado.toUpperCase();

  switch (normalizado) {
    case 'CONFIRMADA':
    case 'ACTIVO':
    case 'ACTIVA':
      return (
        <span className="status-badge status-success">
          <CheckCircle2 size={14} aria-hidden="true" />
          {normalizado === 'CONFIRMADA' ? 'Confirmada / Activa' : 'Activo'}
        </span>
      );
    case 'APROBADA':
      return (
        <span className="status-badge status-info">
          <Send size={14} aria-hidden="true" />
          Aprobada (pendiente confirmar)
        </span>
      );
    case 'PENDIENTE':
      return (
        <span className="status-badge status-warning">
          <Clock size={14} aria-hidden="true" />
          Pendiente / En revisión
        </span>
      );
    case 'RECHAZADA':
      return (
        <span className="status-badge status-danger">
          <XCircle size={14} aria-hidden="true" />
          Rechazada
        </span>
      );
    case 'DECLINADA':
      return (
        <span className="status-badge status-neutral">
          <Ban size={14} aria-hidden="true" />
          Declinada
        </span>
      );
    case 'CERRADO':
    case 'INACTIVO':
      return (
        <span className="status-badge status-neutral">
          <Lock size={14} aria-hidden="true" />
          {normalizado === 'CERRADO' ? 'Cerrado' : 'Inactivo'}
        </span>
      );
    default:
      return <span className="status-badge status-neutral">{estado}</span>;
  }
}
