// Adapted from vue-vben-admin @vben-core/shadcn-ui (MIT).
// Copyright (c) 2024-present, Vben.

import type { VariantProps } from 'class-variance-authority';

import { cva } from 'class-variance-authority';

export const badgeVariants = cva(
  'inline-flex w-fit shrink-0 items-center justify-center gap-1 rounded-full border border-transparent px-2 py-0.5 text-xs font-medium whitespace-nowrap [a&]:hover:ring-1 [a&]:hover:ring-current [a:hover_&]:ring-1 [a:hover_&]:ring-current [&>svg]:pointer-events-none [&>svg]:size-3',
  {
    defaultVariants: {
      appearance: 'filled',
      variant: 'default',
    },
    variants: {
      variant: {
        default: 'bg-primary text-primary-foreground',
        primary: 'bg-primary text-primary-foreground',
        secondary: 'bg-secondary text-secondary-foreground',
        destructive: 'bg-destructive/15 text-destructive',
        error: 'bg-destructive/15 text-destructive',
        success:
          'bg-success/15 text-[color-mix(in_hsl,hsl(var(--success))_42%,black)] dark:text-success',
        warning:
          'bg-warning/20 text-[color-mix(in_hsl,hsl(var(--warning))_38%,black)] dark:text-warning',
        info: 'bg-primary/10 text-primary',
        outline: 'border-border bg-background text-foreground',
        beta: 'border-dashed border-primary bg-transparent text-primary',
        red: 'bg-destructive text-destructive-foreground',
        green: 'bg-success text-foreground',
        orange: 'bg-warning text-foreground',
        blue: 'bg-primary text-primary-foreground',
        purple: 'bg-purple-600 text-white',
        teal: 'bg-teal-600 text-white',
        neutral: 'bg-muted-foreground text-background',
      },
      appearance: {
        filled: '',
        dot: 'gap-1.5 border-border bg-transparent text-foreground',
      },
    },
  },
);

const DOT_CLASS: Record<string, string> = {
  default: 'bg-primary',
  destructive: 'bg-destructive',
  error: 'bg-destructive',
  info: 'bg-primary',
  neutral: 'bg-muted-foreground',
  primary: 'bg-primary',
  secondary: 'bg-muted-foreground',
  success: 'bg-success',
  warning: 'bg-warning',
};

export function badgeDotClass(
  variant: BadgeVariants['variant'] | undefined,
): string | null {
  if (!variant) return null;
  return DOT_CLASS[variant] ?? null;
}

export type BadgeVariants = VariantProps<typeof badgeVariants>;
export type BadgeAppearance = NonNullable<BadgeVariants['appearance']>;
