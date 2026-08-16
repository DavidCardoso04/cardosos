"use client";

import { useLocale } from "@/lib/i18n/LocaleProvider";
import { PageHeader } from "@/components/layout/PageHeader";
import { ContactForm } from "./ContactForm";

export function ContactPageContent() {
  const { t } = useLocale();

  return (
    <div className="mx-auto max-w-[1120px] px-[clamp(20px,3.4vw,56px)] py-14">
      <PageHeader label={t.contact.label} lead={t.contact.lead} />
      <ContactForm />
    </div>
  );
}
