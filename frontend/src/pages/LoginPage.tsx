import { useState, type FormEvent } from "react"
import { Link, useNavigate } from "react-router-dom"
import { useAuth } from "@/hooks/useAuth"
import { extractErrorMessage } from "@/api/client"

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    setLoading(true)
    try {
      await login(email, password)
      navigate("/")
    } catch (err) {
      setError(extractErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  const fillMock = () => {
    setEmail("teste@librassign.com")
    setPassword("123456")
  }

  return (
    <div className="bg-surface min-h-screen flex font-sans text-on-surface relative overflow-x-hidden w-full">
      <div className="flex w-full min-h-screen">
        {/* Left Panel: Brand Area */}
        <div className="hidden lg:flex w-1/2 bg-brand-gradient flex-col justify-between p-2xl relative overflow-hidden text-on-primary">
          {/* Decorative abstract pattern/circles */}
          <div className="absolute top-0 right-0 w-[800px] h-[800px] bg-white/5 rounded-full blur-3xl -translate-y-1/2 translate-x-1/3"></div>
          <div className="absolute bottom-0 left-0 w-[600px] h-[600px] bg-white/10 rounded-full blur-3xl translate-y-1/3 -translate-x-1/4"></div>
          
          <div className="relative z-10 flex items-center gap-xs">
            <div className="h-10 w-10 bg-white rounded-lg flex items-center justify-center shadow-sm overflow-hidden p-1">
              <img alt="LibrasSign Logo" className="h-full w-full object-contain" src="/logo.png" />
            </div>
            <span className="font-headline-md text-headline-md font-bold tracking-tight text-white">LibrasSign</span>
          </div>
          
          <div className="relative z-10 max-w-[480px]">
            <h2 className="font-display-lg text-display-lg text-white mb-md">Comunicação sem barreiras</h2>
            <p className="font-body-lg text-body-lg text-primary-fixed opacity-90">
              Conectando pessoas através da Língua Brasileira de Sinais. Uma plataforma inclusiva e acessível para todos.
            </p>
          </div>
          
          <div className="relative z-10 flex gap-sm text-primary-fixed opacity-80 font-label-md text-label-md">
            <span>© 2026 LibrasSign.</span>
            <span>Acessibilidade para todos.</span>
          </div>
        </div>

        {/* Right Panel: Form Area */}
        <div className="w-full lg:w-1/2 flex flex-col min-h-screen bg-surface-container-lowest relative">
          {/* Mobile Header */}
          <div className="lg:hidden flex items-center gap-xs p-md border-b border-outline-variant/30">
            <div className="h-8 w-8 bg-surface-container rounded-lg flex items-center justify-center shadow-sm overflow-hidden p-0.5">
              <img alt="LibrasSign Logo" className="h-full w-full object-contain" src="/logo.png" />
            </div>
            <span className="font-label-lg text-label-lg font-bold text-on-surface">LibrasSign</span>
          </div>

          <main className="flex-grow flex items-center justify-center p-sm md:p-xl w-full">
            <div className="w-full max-w-[400px] flex flex-col">
              <div className="mb-xl text-center lg:text-left">
                <h1 className="font-headline-lg-mobile md:font-headline-lg text-headline-lg-mobile md:text-headline-lg text-on-surface mb-base">
                  Entrar na conta
                </h1>
                <p className="font-body-md text-body-md text-on-surface-variant flex items-center justify-center lg:justify-start gap-2">
                  Bem-vindo de volta! Insira seus dados.
                  <button type="button" onClick={fillMock} className="text-xs bg-primary/10 text-primary px-2 py-1 rounded hover:bg-primary/20 transition-colors" title="Preencher login de teste">
                    Mock
                  </button>
                </p>
              </div>

              <form className="flex flex-col gap-md" onSubmit={handleSubmit}>
                <div className="flex flex-col gap-base">
                  <label className="font-label-md text-label-md text-on-surface" htmlFor="email">E-mail</label>
                  <div className="relative flex items-center">
                    <span className="material-symbols-outlined absolute left-sm text-outline pointer-events-none">mail</span>
                    <input 
                      className="w-full h-12 pl-[44px] pr-sm bg-surface border border-outline-variant rounded-lg text-body-md font-body-md text-on-surface placeholder:text-outline-variant focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" 
                      id="email" 
                      placeholder="seu@email.com" 
                      required 
                      type="email" 
                      value={email}
                      onChange={e => setEmail(e.target.value)}
                    />
                  </div>
                </div>

                <div className="flex flex-col gap-base">
                  <div className="flex justify-between items-center">
                    <label className="font-label-md text-label-md text-on-surface" htmlFor="password">Senha</label>
                    <a className="font-label-md text-label-md text-primary hover:text-primary-container transition-colors" href="#">Esqueceu a senha?</a>
                  </div>
                  <div className="relative flex items-center">
                    <span className="material-symbols-outlined absolute left-sm text-outline pointer-events-none">lock</span>
                    <input 
                      className="w-full h-12 pl-[44px] pr-sm bg-surface border border-outline-variant rounded-lg text-body-md font-body-md text-on-surface placeholder:text-outline-variant focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all" 
                      id="password" 
                      placeholder="••••••••" 
                      required 
                      type="password" 
                      value={password}
                      onChange={e => setPassword(e.target.value)}
                    />
                  </div>
                </div>

                {error && <p className="text-sm font-label-md text-error">{error}</p>}

                <button 
                  className={`mt-sm w-full h-12 bg-primary text-on-primary font-label-lg text-label-lg rounded-full flex items-center justify-center hover:bg-primary/90 active:scale-[0.98] transition-all relative overflow-hidden group ${loading ? 'is-loading cursor-not-allowed' : ''}`} 
                  disabled={loading}
                  type="submit"
                >
                  <span className={`btn-text transition-opacity ${loading ? 'opacity-0' : 'opacity-100'}`}>Entrar</span>
                  {loading && (
                    <span className="material-symbols-outlined absolute animate-spin" style={{ fontVariationSettings: '"wght" 300' }}>
                      progress_activity
                    </span>
                  )}
                </button>
              </form>

              <div className="mt-xl">
                <div className="relative flex items-center py-sm">
                  <div className="flex-grow border-t border-outline-variant"></div>
                  <span className="flex-shrink-0 mx-sm text-on-surface-variant font-label-md text-label-md bg-surface-container-lowest px-2">Ou continue com</span>
                  <div className="flex-grow border-t border-outline-variant"></div>
                </div>

                <div className="flex gap-sm mt-sm">
                  <button className="flex-1 h-12 flex items-center justify-center gap-xs border border-outline-variant rounded-lg hover:bg-surface-container transition-colors" type="button">
                    <svg className="w-5 h-5" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                      <path d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z" fill="#4285F4"></path>
                      <path d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" fill="#34A853"></path>
                      <path d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z" fill="#FBBC05"></path>
                      <path d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z" fill="#EA4335"></path>
                    </svg>
                    <span className="font-label-md text-label-md text-on-surface">Google</span>
                  </button>
                  <button className="flex-1 h-12 flex items-center justify-center gap-xs border border-outline-variant rounded-lg hover:bg-surface-container transition-colors" type="button">
                    <svg className="w-5 h-5" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                      <path d="M12 2C6.477 2 2 6.477 2 12c0 4.991 3.657 9.128 8.438 9.878v-6.987h-2.54V12h2.54V9.797c0-2.506 1.492-3.89 3.777-3.89 1.094 0 2.238.195 2.238.195v2.46h-1.26c-1.243 0-1.63.771-1.63 1.562V12h2.773l-.443 2.89h-2.33v6.988C18.343 21.128 22 16.991 22 12c0-5.523-4.477-10-10-10z" fill="#1877F2"></path>
                    </svg>
                    <span className="font-label-md text-label-md text-on-surface">Facebook</span>
                  </button>
                </div>
              </div>

              <div className="mt-xl text-center">
                <span className="font-body-md text-body-md text-on-surface-variant">Não tem uma conta?</span>
                <Link className="font-label-md text-label-md text-primary ml-base hover:text-primary-container hover:underline underline-offset-4 decoration-2 transition-all" to="/register">Cadastre-se</Link>
              </div>
            </div>
          </main>

          <footer className="lg:hidden w-full py-md flex flex-col md:flex-row justify-center items-center gap-sm mt-auto pb-lg border-t border-outline-variant/30 px-md">
            <div className="flex flex-wrap justify-center items-center gap-x-sm gap-y-1">
              <a className="font-label-md text-label-md text-on-surface-variant hover:text-primary transition-colors cursor-pointer" href="#">Privacidade</a>
              <span className="text-outline-variant hidden sm:inline">•</span>
              <a className="font-label-md text-label-md text-on-surface-variant hover:text-primary transition-colors cursor-pointer" href="#">Termos</a>
              <span className="text-outline-variant hidden sm:inline">•</span>
              <a className="font-label-md text-label-md text-on-surface-variant hover:text-primary transition-colors cursor-pointer" href="#">Ajuda</a>
            </div>
          </footer>

          {/* Desktop minimal footer */}
          <div className="hidden lg:flex w-full p-md justify-end items-center gap-sm mt-auto">
            <a className="font-label-md text-label-md text-on-surface-variant hover:text-primary transition-colors cursor-pointer" href="#">Privacidade</a>
            <span className="text-outline-variant">•</span>
            <a className="font-label-md text-label-md text-on-surface-variant hover:text-primary transition-colors cursor-pointer" href="#">Termos</a>
            <span className="text-outline-variant">•</span>
            <a className="font-label-md text-label-md text-on-surface-variant hover:text-primary transition-colors cursor-pointer" href="#">Ajuda</a>
          </div>
        </div>
      </div>
    </div>
  )
}
