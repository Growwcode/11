import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { useNavigate } from 'react-router-dom'
import { isAxiosError } from 'axios'
import { adminLogin } from '@/services/authService'
import { useAuthStore } from '@/store/authStore'

const schema = z.object({
  email: z.string().email('Enter a valid email'),
  password: z.string().min(8, 'Password is required'),
})

type FormValues = z.infer<typeof schema>

export function LoginPage() {
  const navigate = useNavigate()
  const setSession = useAuthStore((s) => s.setSession)
  const [error, setError] = useState<string | null>(null)
  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { email: 'admin@playnova.local', password: 'ChangeMeAdmin@123' },
  })

  async function onSubmit(values: FormValues) {
    setError(null)
    try {
      const auth = await adminLogin(values.email, values.password)
      setSession(auth.principal, auth.accessToken)
      navigate('/')
    } catch (err) {
      setError(isAxiosError(err) ? err.response?.data?.message ?? 'Login failed' : 'Login failed')
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-navy px-4">
      <form
        onSubmit={form.handleSubmit(onSubmit)}
        className="w-full max-w-md rounded-2xl bg-white p-8 shadow-[0_20px_50px_rgba(0,0,0,0.25)]"
      >
        <p className="font-heading text-sm font-bold tracking-[0.2em] text-electric">PLAYNOVA</p>
        <h1 className="mt-2 text-2xl font-extrabold text-navy">Admin Console</h1>
        <p className="mt-2 text-sm text-muted">Sign in with your administrator credentials.</p>

        <div className="mt-6 space-y-4">
          <div>
            <label className="mb-1 block text-sm font-medium text-navy">Email</label>
            <input
              className="w-full rounded-lg border border-[#d7deea] px-3 py-2.5 text-sm outline-none focus:border-electric"
              {...form.register('email')}
            />
            {form.formState.errors.email && (
              <p className="mt-1 text-xs text-danger">{form.formState.errors.email.message}</p>
            )}
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium text-navy">Password</label>
            <input
              type="password"
              className="w-full rounded-lg border border-[#d7deea] px-3 py-2.5 text-sm outline-none focus:border-electric"
              {...form.register('password')}
            />
            {form.formState.errors.password && (
              <p className="mt-1 text-xs text-danger">{form.formState.errors.password.message}</p>
            )}
          </div>
          {error && <p className="text-sm text-danger">{error}</p>}
          <button
            type="submit"
            className="w-full rounded-lg bg-electric px-4 py-2.5 text-sm font-semibold text-white hover:bg-[#2b67db]"
          >
            Sign in
          </button>
        </div>
      </form>
    </div>
  )
}
