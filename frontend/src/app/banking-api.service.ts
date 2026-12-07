import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

export interface Beneficiary {
  id: string;
  nom: string;
  prenom: string | null;
  rib: string;
  typePersonne: 'PHYSICAL' | 'LEGAL';
}

export interface Transfer {
  id: string;
  beneficiaryId: string;
  sourceRib: string;
  amount: number;
  description: string | null;
  date: string;
  type: 'NORMAL' | 'INSTANTANEOUS';
  status: 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';
}

@Injectable({ providedIn: 'root' })
export class BankingApiService {
  private readonly http = inject(HttpClient);

  listBeneficiaries(): Promise<Beneficiary[]> {
    return firstValueFrom(this.http.get<Beneficiary[]>('/api/beneficiaries'));
  }

  createBeneficiary(input: Omit<Beneficiary, 'id'>): Promise<Beneficiary> {
    return firstValueFrom(this.http.post<Beneficiary>('/api/beneficiaries', input));
  }

  listTransfers(): Promise<Transfer[]> {
    return firstValueFrom(this.http.get<Transfer[]>('/api/transfers'));
  }

  createTransfer(input: {
    beneficiaryId: string;
    sourceRib: string;
    amount: number;
    description: string;
    type: Transfer['type'];
  }): Promise<Transfer> {
    return firstValueFrom(this.http.post<Transfer>('/api/transfers', input));
  }

  sendMessage(message: string): Promise<{ answer: string }> {
    return firstValueFrom(this.http.post<{ answer: string }>('/api/chat', { message }));
  }
}
