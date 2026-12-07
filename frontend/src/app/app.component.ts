import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BankingApiService, Beneficiary, Transfer } from './banking-api.service';

type Section = 'overview' | 'beneficiaries' | 'transfers' | 'assistant';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  private readonly api = inject(BankingApiService);

  section: Section = 'overview';
  beneficiaries: Beneficiary[] = [];
  transfers: Transfer[] = [];
  loading = false;
  saving = false;
  error = '';
  notice = '';

  beneficiaryForm = { nom: '', prenom: '', rib: '', typePersonne: 'PHYSICAL' as Beneficiary['typePersonne'] };
  transferForm = {
    beneficiaryId: '',
    sourceRib: '',
    amount: 100.01,
    description: '',
    type: 'NORMAL' as Transfer['type']
  };
  message = '';
  messages = [{ from: 'assistant', text: 'Bonjour ! Je peux vous aider à consulter vos bénéficiaires et vos virements.' }];

  ngOnInit(): void {
    void this.refresh();
  }

  async refresh(): Promise<void> {
    this.error = '';
    this.loading = true;
    const results = await Promise.allSettled([
      this.api.listBeneficiaries(),
      this.api.listTransfers()
    ]);
    this.loading = false;
    if (results[0].status === 'fulfilled') {
      this.beneficiaries = results[0].value;
    } else {
      this.error = 'Impossible de charger les bénéficiaires. Vérifiez que les services et la gateway sont démarrés.';
    }
    if (results[1].status === 'fulfilled') {
      this.transfers = results[1].value;
    } else {
      this.error = 'Impossible de charger les virements. Vérifiez que les services et la gateway sont démarrés.';
    }
  }

  async createBeneficiary(): Promise<void> {
    this.saving = true;
    this.error = '';
    this.notice = '';
    try {
      const created = await this.api.createBeneficiary(this.beneficiaryForm);
      this.beneficiaries = [created, ...this.beneficiaries];
      this.beneficiaryForm = { nom: '', prenom: '', rib: '', typePersonne: 'PHYSICAL' };
      this.notice = 'Bénéficiaire ajouté avec succès.';
    } catch (error: unknown) {
      this.error = this.getErrorMessage(error, 'Création du bénéficiaire impossible.');
    } finally {
      this.saving = false;
    }
  }

  async createTransfer(): Promise<void> {
    this.saving = true;
    this.error = '';
    this.notice = '';
    try {
      const created = await this.api.createTransfer(this.transferForm);
      this.transfers = [created, ...this.transfers];
      this.transferForm = { ...this.transferForm, amount: 100.01, description: '' };
      this.notice = 'Ordre de virement créé.';
    } catch (error: unknown) {
      this.error = this.getErrorMessage(error, 'Création du virement impossible.');
    } finally {
      this.saving = false;
    }
  }

  async sendMessage(): Promise<void> {
    const question = this.message.trim();
    if (!question) return;
    this.messages = [...this.messages, { from: 'user', text: question }];
    this.message = '';
    this.error = '';
    try {
      const response = await this.api.sendMessage(question);
      this.messages = [...this.messages, { from: 'assistant', text: response.answer }];
    } catch (error: unknown) {
      this.error = this.getErrorMessage(error, 'Le chatbot est indisponible.');
    }
  }

  private getErrorMessage(error: unknown, fallback: string): string {
    if (typeof error === 'object' && error !== null && 'error' in error) {
      const detail = (error as { error?: { message?: unknown } }).error?.message;
      if (typeof detail === 'string') return detail;
    }
    return fallback;
  }
}
