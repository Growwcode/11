import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { isAxiosError } from 'axios'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { sendOtp, verifyOtp } from '@/services/authService'
import { useAuthStore } from '@/store/authStore'
import type { AuthPurpose } from '@/features/auth/types'

const mobileSchema = z.object({
  mobile: z.string().regex(/^[6-9]\d{9}$/, 'Enter a valid 10-digit Indian mobile number'),
  fullName: z.string().min(2, 'Name must be at least 2 characters').optional().or(z.literal('')),
  termsAccepted: z.boolean().optional(),
  privacyAccepted: z.boolean().optional(),
})

const otpSchema = z.object({
  otp: z.string().regex(/^\d{6}$/, 'Enter the 6-digit OTP'),
})

type MobileForm = z.infer<typeof mobileSchema>
type OtpForm = z.infer<typeof otpSchema>

export function AuthPage() {
  const [params] = useSearchParams()
  const initialMode = (params.get('mode') === 'register' ? 'REGISTER' : 'LOGIN') as AuthPurpose
  const [purpose, setPurpose] = useState<AuthPurpose>(initialMode)
  const [step, setStep] = useState<'mobile' | 'otp'>('mobile')
  const [mobile, setMobile] = useState('')
  const [fullName, setFullName] = useState('')
  const [termsAccepted, setTermsAccepted] = useState(false)
  const [privacyAccepted, setPrivacyAccepted] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [info, setInfo] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const setSession = useAuthStore((s) => s.setSession)
  const navigate = useNavigate()

  const mobileForm = useForm<MobileForm>({
    resolver: zodResolver(mobileSchema),
    defaultValues: { mobile: '', fullName: '', termsAccepted: false, privacyAccepted: false },
  })

  const otpForm = useForm<OtpForm>({
    resolver: zodResolver(otpSchema),
    defaultValues: { otp: '' },
  })

  async function onSendOtp(values: MobileForm) {
    setError(null)
    setInfo(null)
    setLoading(true)
    try {
      if (purpose === 'REGISTER' && (!values.termsAccepted || !values.privacyAccepted)) {
        setError('Please accept Terms and Privacy to continue.')
        return
      }
      await sendOtp({
        mobile: values.mobile,
        purpose,
        termsAccepted: values.termsAccepted,
        privacyAccepted: values.privacyAccepted,
      })
      setMobile(values.mobile)
      setFullName(values.fullName ?? '')
      setTermsAccepted(Boolean(values.termsAccepted))
      setPrivacyAccepted(Boolean(values.privacyAccepted))
      setStep('otp')
      setInfo('OTP sent. In local development use code 123456.')
    } catch (err) {
      setError(extractError(err))
    } finally {
      setLoading(false)
    }
  }

  async function onVerifyOtp(values: OtpForm) {
    setError(null)
    setLoading(true)
    try {
      const auth = await verifyOtp({
        mobile,
        otp: values.otp,
        purpose,
        fullName: purpose === 'REGISTER' ? fullName : undefined,
        termsAccepted,
        privacyAccepted,
      })
      setSession(auth.principal, auth.accessToken)
      navigate('/')
    } catch (err) {
      setError(extractError(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="px-3 py-6">
      <Card className="w-full">
        <div className="mb-5 flex gap-2 rounded-xl bg-surface p-1">
          {(['LOGIN', 'REGISTER'] as AuthPurpose[]).map((mode) => (
            <button
              key={mode}
              type="button"
              className={`flex-1 rounded-lg px-3 py-2 text-sm font-semibold transition ${
                purpose === mode ? 'bg-brand text-white shadow-sm' : 'text-muted'
              }`}
              onClick={() => {
                setPurpose(mode)
                setStep('mobile')
                setError(null)
                setInfo(null)
              }}
            >
              {mode === 'LOGIN' ? 'Login' : 'Register'}
            </button>
          ))}
        </div>

        <h1 className="text-xl font-extrabold text-navy">
          {purpose === 'LOGIN' ? 'Welcome back' : 'Join PLAYNOVA'}
        </h1>
        <p className="mt-1 text-xs text-muted">Mobile OTP · Free to play · No deposits</p>

        {step === 'mobile' ? (
          <form className="mt-5 space-y-4" onSubmit={mobileForm.handleSubmit(onSendOtp)}>
            {purpose === 'REGISTER' && (
              <div>
                <label className="mb-1 block text-sm font-medium text-navy">Full name</label>
                <input
                  className="w-full rounded-lg border border-[#e0e0e0] px-3 py-2.5 text-sm outline-none focus:border-brand"
                  {...mobileForm.register('fullName')}
                />
                {mobileForm.formState.errors.fullName && (
                  <p className="mt-1 text-xs text-danger">{mobileForm.formState.errors.fullName.message}</p>
                )}
              </div>
            )}
            <div>
              <label className="mb-1 block text-sm font-medium text-navy">Mobile number</label>
              <input
                className="w-full rounded-lg border border-[#e0e0e0] px-3 py-2.5 text-sm outline-none focus:border-brand"
                placeholder="9876543210"
                {...mobileForm.register('mobile')}
              />
              {mobileForm.formState.errors.mobile && (
                <p className="mt-1 text-xs text-danger">{mobileForm.formState.errors.mobile.message}</p>
              )}
            </div>
            {purpose === 'REGISTER' && (
              <div className="space-y-2 text-sm text-muted">
                <label className="flex items-start gap-2">
                  <input type="checkbox" {...mobileForm.register('termsAccepted')} className="mt-1" />
                  <span>
                    I agree to the <Link to="/legal/terms" className="text-brand">Terms</Link>
                  </span>
                </label>
                <label className="flex items-start gap-2">
                  <input type="checkbox" {...mobileForm.register('privacyAccepted')} className="mt-1" />
                  <span>
                    I agree to the <Link to="/legal/privacy" className="text-brand">Privacy Policy</Link>
                  </span>
                </label>
              </div>
            )}
            {error && <p className="text-sm text-danger">{error}</p>}
            <Button type="submit" disabled={loading} className="w-full">
              {loading ? 'Sending…' : 'Send OTP'}
            </Button>
          </form>
        ) : (
          <form className="mt-5 space-y-4" onSubmit={otpForm.handleSubmit(onVerifyOtp)}>
            <p className="text-sm text-muted">
              Enter the OTP sent to <span className="font-semibold text-navy">{mobile}</span>
            </p>
            <div>
              <label className="mb-1 block text-sm font-medium text-navy">OTP</label>
              <input
                className="w-full rounded-lg border border-[#e0e0e0] px-3 py-2.5 text-sm tracking-[0.3em] outline-none focus:border-brand"
                placeholder="123456"
                {...otpForm.register('otp')}
              />
              {otpForm.formState.errors.otp && (
                <p className="mt-1 text-xs text-danger">{otpForm.formState.errors.otp.message}</p>
              )}
            </div>
            {info && <p className="text-sm text-brand">{info}</p>}
            {error && <p className="text-sm text-danger">{error}</p>}
            <Button type="submit" disabled={loading} className="w-full">
              {loading ? 'Verifying…' : 'Verify & Continue'}
            </Button>
            <button
              type="button"
              className="text-sm font-medium text-muted hover:text-navy"
              onClick={() => setStep('mobile')}
            >
              Change mobile number
            </button>
          </form>
        )}
      </Card>
    </div>
  )
}

function extractError(err: unknown) {
  if (isAxiosError(err)) {
    return err.response?.data?.message ?? 'Request failed'
  }
  return 'Something went wrong'
}
