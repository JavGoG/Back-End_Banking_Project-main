ALTER TABLE public.accounts
    ADD COLUMN IF NOT EXISTS type varchar(30);

UPDATE public.accounts
SET type = 'SAVINGS'
WHERE type IS NULL;

ALTER TABLE public.accounts
    DROP CONSTRAINT IF EXISTS accounts_type_check;

ALTER TABLE public.accounts
    ADD CONSTRAINT accounts_type_check
        CHECK (type IN ('SAVINGS', 'MARKET', 'BROKERAGE'));

ALTER TABLE public.accounts
    ALTER COLUMN type SET NOT NULL;

ALTER TABLE public.customers
    ADD COLUMN IF NOT EXISTS role varchar(30);

UPDATE public.customers
SET role = 'CUSTOMER'
WHERE role IS NULL;

ALTER TABLE public.customers
    DROP CONSTRAINT IF EXISTS customers_role_check;

ALTER TABLE public.customers
    ADD CONSTRAINT customers_role_check
        CHECK (role IN ('CUSTOMER', 'ADMIN'));

ALTER TABLE public.customers
    ALTER COLUMN role SET NOT NULL;