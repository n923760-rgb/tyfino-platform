export type Admin = { id: string; email: string; role: "owner" | "admin" | "support" };

export type ActivationSummary = {
  totalCodes: number;
  availableCodes: number;
  activeLicenses: number;
  boundDevices: number;
};

type ActivationRecordStatus = "unused" | "active" | "revoked";
export type ActivationStatus = ActivationRecordStatus | "expired";

export type Activation = {
  id: string;
  codeSuffix: string;
  licenseKind: "one_year" | "lifetime";
  status: ActivationRecordStatus;
  effectiveStatus?: ActivationStatus;
  preActivationExpiresAt: string | null;
  activatedAt: string | null;
  grantStartsAt: string | null;
  grantExpiresAt: string | null;
  deviceBound: boolean;
  customerName: string | null;
  phoneNumber: string | null;
  externalReference: string | null;
  adminLabel: string | null;
  internalNote: string | null;
  createdAt: string;
};

export type AuditLog = {
  id: string;
  action: string;
  entityType: string;
  entityId: string | null;
  metadata: Record<string, unknown>;
  ipAddress: string | null;
  createdAt: string;
  adminEmail: string | null;
};
