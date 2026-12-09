import { type LegalSection, LegalDocument } from "@/widgets/legal-document";

const sections: LegalSection[] = [
  { title: "Общие положения", body: "Соглашение регулирует использование сервиса Expense Tracker для учёта личных расходов." },
  { title: "Учётная запись", body: "Пользователь отвечает за сохранность пароля и достоверность указанных данных." },
  { title: "Использование сервиса", body: "Сервис предоставляется «как есть»; запрещено использовать его в незаконных целях." },
  { title: "Изменение условий", body: "Условия могут обновляться; актуальная редакция всегда доступна на этой странице." },
];

export function TermsPage() {
  return <LegalDocument title="Пользовательское соглашение" sections={sections} />;
}
