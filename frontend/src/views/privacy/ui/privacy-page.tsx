import { type LegalSection, LegalDocument } from "@/widgets/legal-document";

const sections: LegalSection[] = [
  { title: "Какие данные мы собираем", body: "Имя, email и данные о расходах, которые вы вносите в сервис." },
  { title: "Цели обработки", body: "Предоставление доступа к сервису и хранение вашей истории расходов." },
  { title: "Хранение и защита", body: "Пароли хранятся только в виде хэша; данные не передаются третьим лицам." },
  { title: "Ваши права", body: "Вы можете запросить изменение или удаление своих персональных данных." },
];

export function PrivacyPage() {
  return <LegalDocument title="Политика обработки персональных данных" sections={sections} />;
}
