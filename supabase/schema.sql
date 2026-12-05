-- =============================================================================
-- TabungYuk — skema Supabase
-- Jalankan seluruh berkas ini di Supabase Dashboard > SQL Editor > New query.
-- Aman dijalankan berulang kali (idempotent).
-- =============================================================================

create extension if not exists pgcrypto;

-- ---------------------------------------------------------------------------
-- 1. savings_goals — target tabungan
-- ---------------------------------------------------------------------------
create table if not exists public.savings_goals (
    id             uuid primary key default gen_random_uuid(),
    -- Diisi otomatis dari sesi login; pengguna tidak pernah mengirim nilai ini.
    owner          uuid not null default auth.uid() references auth.users (id) on delete cascade,
    nama           text not null check (char_length(btrim(nama)) > 0),
    nominal_target bigint not null check (nominal_target > 0),
    terkumpul      bigint not null default 0 check (terkumpul >= 0),
    tenggat        date,
    dibuat_pada    timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- 2. transactions — catatan menabung & pengeluaran
-- ---------------------------------------------------------------------------
create table if not exists public.transactions (
    id          uuid primary key default gen_random_uuid(),
    owner       uuid not null default auth.uid() references auth.users (id) on delete cascade,
    jenis       text not null check (jenis in ('MENABUNG', 'PENGELUARAN')),
    nominal     bigint not null check (nominal > 0),
    kategori    text,
    catatan     text not null default '',
    waktu       timestamptz not null default now(),
    dibuat_pada timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- 3. tracked_apps — aplikasi e-commerce / m-banking yang dipantau
--    Hanya menyimpan package name dan status aktif. Tidak ada data transaksi,
--    nomor rekening, PIN, atau isi notifikasi aplikasi lain.
-- ---------------------------------------------------------------------------
create table if not exists public.tracked_apps (
    id           uuid primary key default gen_random_uuid(),
    owner        uuid not null default auth.uid() references auth.users (id) on delete cascade,
    package_name text not null check (char_length(btrim(package_name)) > 0),
    label        text not null default '',
    aktif        boolean not null default true,
    dibuat_pada  timestamptz not null default now(),
    unique (owner, package_name)
);

-- ---------------------------------------------------------------------------
-- Indeks untuk query yang dipakai aplikasi
-- ---------------------------------------------------------------------------
create index if not exists savings_goals_owner_idx on public.savings_goals (owner, dibuat_pada);
create index if not exists transactions_owner_idx on public.transactions (owner, waktu desc);

-- ---------------------------------------------------------------------------
-- Row Level Security: setiap pengguna hanya bisa melihat dan mengubah datanya
-- sendiri. `owner` otomatis berisi auth.uid() sehingga klausa WITH CHECK lolos.
-- ---------------------------------------------------------------------------
alter table public.savings_goals enable row level security;
alter table public.transactions enable row level security;
alter table public.tracked_apps enable row level security;

drop policy if exists "savings_goals milik sendiri" on public.savings_goals;
create policy "savings_goals milik sendiri" on public.savings_goals
    for all to authenticated
    using (owner = auth.uid())
    with check (owner = auth.uid());

drop policy if exists "transactions milik sendiri" on public.transactions;
create policy "transactions milik sendiri" on public.transactions
    for all to authenticated
    using (owner = auth.uid())
    with check (owner = auth.uid());

drop policy if exists "tracked_apps milik sendiri" on public.tracked_apps;
create policy "tracked_apps milik sendiri" on public.tracked_apps
    for all to authenticated
    using (owner = auth.uid())
    with check (owner = auth.uid());

-- ---------------------------------------------------------------------------
-- Hak akses untuk pengguna yang sudah login (anon tidak diberi hak apa pun)
-- ---------------------------------------------------------------------------
grant usage on schema public to authenticated;
grant select, insert, update, delete on public.savings_goals to authenticated;
grant select, insert, update, delete on public.transactions to authenticated;
grant select, insert, update, delete on public.tracked_apps to authenticated;
