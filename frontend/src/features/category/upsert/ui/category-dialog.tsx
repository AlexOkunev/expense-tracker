"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { AlertCircle, Check } from "lucide-react";
import { RadioGroup } from "radix-ui";
import { type ReactNode, useState, useTransition } from "react";
import { Controller, useForm, useWatch } from "react-hook-form";
import {
  CATEGORY_COLOR_LABELS,
  CATEGORY_COLORS,
  CATEGORY_ICON_LABELS,
  CATEGORY_ICONS,
  type Category,
  CategoryIcon,
  type CategoryIconId,
} from "@/entities/category";
import { applyFormResult } from "@/shared/lib/form";
import { Alert, AlertDescription } from "@/shared/ui/alert";
import { Button } from "@/shared/ui/button";
import {
  Dialog,
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/shared/ui/dialog";
import { Field, FieldError, FieldGroup, FieldLabel } from "@/shared/ui/field";
import { InputField } from "@/shared/ui/input-field";
import { saveCategory } from "../api/save-category";
import { type CategoryValues, categorySchema } from "../model/schema";

type CategoryDialogProps = {
  /** Редактируемая категория; без неё диалог создаёт новую. */
  category?: Category;
  trigger: ReactNode;
};

function initialValues(category?: Category): CategoryValues {
  return category
    ? { name: category.name, color: category.color, icon: category.icon }
    : { name: "", color: CATEGORY_COLORS[0], icon: "shopping-cart" };
}

/** Диалог с формой создания или редактирования категории: название, цвет и иконка. */
export function CategoryDialog({ category, trigger }: CategoryDialogProps) {
  const [open, setOpen] = useState(false);
  const [isPending, startTransition] = useTransition();
  const [formError, setFormError] = useState<string>();
  const form = useForm<CategoryValues>({
    resolver: zodResolver(categorySchema),
    defaultValues: initialValues(category),
  });
  const [name, color, icon] = useWatch({ control: form.control, name: ["name", "color", "icon"] });

  const onOpenChange = (next: boolean) => {
    if (next) {
      form.reset(initialValues(category));
      setFormError(undefined);
    }
    setOpen(next);
  };

  const onSubmit = form.handleSubmit((values) => {
    setFormError(undefined);
    startTransition(async () => {
      const result = await saveCategory(values, category?.id);
      const error = applyFormResult(form, result);
      if (result.fieldErrors || error) {
        setFormError(error);
      } else {
        setOpen(false);
      }
    });
  });

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogTrigger asChild>{trigger}</DialogTrigger>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{category ? "Изменить категорию" : "Новая категория"}</DialogTitle>
          <DialogDescription>Цвет и иконка помогают быстро находить категорию в списках.</DialogDescription>
        </DialogHeader>
        <form onSubmit={onSubmit} noValidate>
          <FieldGroup>
            {formError && (
              <Alert variant="destructive">
                <AlertCircle />
                <AlertDescription>{formError}</AlertDescription>
              </Alert>
            )}

            <div className="flex items-end gap-3">
              <CategoryIcon icon={icon} color={color} className="size-10" />
              <div className="flex-1">
                <InputField
                  control={form.control}
                  name="name"
                  label="Название"
                  placeholder="Например, Продукты"
                  autoComplete="off"
                  maxLength={50}
                />
              </div>
            </div>

            <Controller
              control={form.control}
              name="color"
              render={({ field, fieldState }) => (
                <Field data-invalid={fieldState.invalid}>
                  <FieldLabel id="category-color-label">Цвет</FieldLabel>
                  {/* Radix RadioGroup: выбор стрелками и один tab-stop на группу */}
                  <RadioGroup.Root
                    aria-labelledby="category-color-label"
                    value={field.value.toUpperCase()}
                    onValueChange={field.onChange}
                    className="flex flex-wrap gap-2"
                  >
                    {CATEGORY_COLORS.map((option) => (
                      <RadioGroup.Item
                        key={option}
                        value={option}
                        aria-label={CATEGORY_COLOR_LABELS[option]}
                        title={CATEGORY_COLOR_LABELS[option]}
                        className="flex size-8 items-center justify-center rounded-full text-white ring-offset-2 ring-offset-background transition-shadow focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none data-[state=checked]:ring-2 data-[state=checked]:ring-foreground/70"
                        style={{ backgroundColor: option }}
                      >
                        <RadioGroup.Indicator>
                          <Check className="size-4" strokeWidth={3} />
                        </RadioGroup.Indicator>
                      </RadioGroup.Item>
                    ))}
                  </RadioGroup.Root>
                  {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
                </Field>
              )}
            />

            <Controller
              control={form.control}
              name="icon"
              render={({ field, fieldState }) => (
                <Field data-invalid={fieldState.invalid}>
                  <FieldLabel id="category-icon-label">Иконка</FieldLabel>
                  <RadioGroup.Root
                    aria-labelledby="category-icon-label"
                    value={field.value}
                    onValueChange={field.onChange}
                    className="grid max-h-44 grid-cols-8 gap-1.5 overflow-y-auto rounded-lg border p-2"
                  >
                    {(Object.entries(CATEGORY_ICONS) as [CategoryIconId, (typeof CATEGORY_ICONS)[CategoryIconId]][]).map(
                      ([id, Icon]) => (
                        <RadioGroup.Item
                          key={id}
                          value={id}
                          aria-label={CATEGORY_ICON_LABELS[id]}
                          title={CATEGORY_ICON_LABELS[id]}
                          className="flex aspect-square items-center justify-center rounded-md text-muted-foreground transition-colors hover:bg-accent hover:text-accent-foreground focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none data-[state=checked]:bg-accent"
                          style={field.value === id ? { color } : undefined}
                        >
                          <Icon className="size-5" />
                        </RadioGroup.Item>
                      ),
                    )}
                  </RadioGroup.Root>
                  {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
                </Field>
              )}
            />

            <DialogFooter>
              <DialogClose asChild>
                <Button type="button" variant="outline">
                  Отмена
                </Button>
              </DialogClose>
              <Button type="submit" className="font-bold" disabled={isPending || !name.trim()}>
                {isPending ? "Сохраняем…" : "Сохранить"}
              </Button>
            </DialogFooter>
          </FieldGroup>
        </form>
      </DialogContent>
    </Dialog>
  );
}
