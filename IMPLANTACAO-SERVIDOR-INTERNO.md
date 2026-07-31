# Implantação no servidor interno (demo para o time de Marketing)

Objetivo: colocar o sistema (frontend + backend + banco) rodando num servidor Linux limpo,
acessível pela rede interna, só para o pessoal de MKT visualizar o design e mandar feedback.
**Não é produção** — sem HTTPS, sem segredo forte, sem hardening. Quando for publicar de
verdade, revisitar a seção "Antes de virar produção" no final deste arquivo.

Em todo lugar abaixo, troque `SEU_IP_AQUI` pelo IP (ou hostname) real do servidor na rede
interna — é ele que o navegador do pessoal de MKT vai acessar.

## Arquitetura

- **PostgreSQL**: roda local no servidor, só acessível pelo próprio backend (localhost:5432).
- **Backend** (Spring Boot, `.jar` executável): roda na porta 8080, como serviço systemd (sobe
  sozinho se o servidor reiniciar).
- **Frontend** (build estático do Vite/React): servido pelo **Nginx** na porta 80.
- O navegador acessa `http://SEU_IP_AQUI` (frontend) e o JS do frontend chama diretamente
  `http://SEU_IP_AQUI:8080` (backend) — por isso a porta 8080 também precisa estar liberada.

## Passo 1 — instalar dependências no servidor

Via SSH, no servidor:

```bash
sudo apt update
sudo apt install -y openjdk-17-jre-headless postgresql nginx
```

(`jre-headless` basta — não precisamos compilar Java *no servidor*, só rodar o `.jar` que já
vamos gerar no seu Windows.)

## Passo 2 — banco de dados

O `application.yml` usa por padrão usuário `postgres` / senha `postgres` no banco `postgres`
(igual seu ambiente local) — mais simples deixar assim para a demo. Definir essa senha:

```bash
sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'postgres';"
```

O Flyway cria as tabelas sozinho no primeiro start do backend — não precisa criar schema manualmente.

## Passo 3 — build local (no seu Windows, antes de mandar pro servidor)

**Backend** — gera o `.jar` executável:

```powershell
cd C:\Users\felip\Documents\PROJETO PESQUISA\03-backend
.\gradlew.bat bootJar
```

Isso gera `03-backend\build\libs\rh-analytics-backend-0.1.0.jar` (nome pode variar um pouco,
confira o que apareceu em `build\libs`).

**Frontend** — gera os arquivos estáticos, já apontando para o IP do servidor:

```powershell
cd C:\Users\felip\Documents\PROJETO PESQUISA\04-frontend
```

Cria um arquivo `.env.production` nessa pasta (`04-frontend\.env.production`) com:

```
VITE_API_BASE_URL=http://SEU_IP_AQUI:8080
```

Depois builda:

```powershell
npm run build
```

Isso gera a pasta `04-frontend\dist` com os arquivos estáticos já configurados pra falar com o
backend no IP certo.

## Passo 4 — transferir os arquivos pro servidor

Do Windows (PowerShell, com `scp` — vem com o Git for Windows/OpenSSH; se não tiver, usa
WinSCP/FileZilla do mesmo jeito):

```powershell
scp "03-backend\build\libs\rh-analytics-backend-0.1.0.jar" usuario@SEU_IP_AQUI:/tmp/backend.jar
scp -r "04-frontend\dist" usuario@SEU_IP_AQUI:/tmp/frontend-dist
```

No servidor, organiza em lugares fixos:

```bash
sudo mkdir -p /opt/pesquisa-nr1
sudo mv /tmp/backend.jar /opt/pesquisa-nr1/backend.jar
sudo mv /tmp/frontend-dist /var/www/pesquisa-nr1
```

## Passo 5 — `.env` do backend (só o essencial, sem segredo)

```bash
sudo tee /opt/pesquisa-nr1/.env > /dev/null <<'EOF'
APP_PUBLIC_BASE_URL=http://SEU_IP_AQUI:8080
PUBLIC_FRONTEND_URL=http://SEU_IP_AQUI
CORS_ALLOWED_ORIGIN=http://SEU_IP_AQUI
EOF
```

(Lembra de trocar `SEU_IP_AQUI` pelo IP real nas 3 linhas.) O resto (banco, JWT, chave de IA)
fica no valor padrão do `application.yml` — suficiente pra essa demo.

## Passo 6 — rodar o backend como serviço (systemd)

```bash
sudo tee /etc/systemd/system/pesquisa-nr1-backend.service > /dev/null <<'EOF'
[Unit]
Description=Pesquisa NR1 - Backend
After=network.target postgresql.service

[Service]
WorkingDirectory=/opt/pesquisa-nr1
EnvironmentFile=/opt/pesquisa-nr1/.env
ExecStart=/usr/bin/java -jar /opt/pesquisa-nr1/backend.jar
Restart=on-failure
User=root

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload
sudo systemctl enable --now pesquisa-nr1-backend
sudo systemctl status pesquisa-nr1-backend
```

O `status` precisa mostrar `active (running)`. Se der erro, ver o log completo com:

```bash
sudo journalctl -u pesquisa-nr1-backend -f
```

## Passo 7 — Nginx servindo o frontend

```bash
sudo tee /etc/nginx/sites-available/pesquisa-nr1 > /dev/null <<'EOF'
server {
    listen 80;
    server_name _;
    root /var/www/pesquisa-nr1;
    index index.html;

    # SPA (React Router): qualquer rota que não seja um arquivo real cai
    # pro index.html, senão dar F5 em /empresas/3 vira 404 no Nginx.
    location / {
        try_files $uri $uri/ /index.html;
    }
}
EOF

sudo rm -f /etc/nginx/sites-enabled/default
sudo ln -sf /etc/nginx/sites-available/pesquisa-nr1 /etc/nginx/sites-enabled/pesquisa-nr1
sudo nginx -t
sudo systemctl restart nginx
```

## Passo 8 — firewall

Se o servidor tiver `ufw` ativo, libera as duas portas:

```bash
sudo ufw allow 80/tcp
sudo ufw allow 8080/tcp
```

## Passo 9 — checklist final

1. Abre `http://SEU_IP_AQUI` num navegador (de outra máquina na mesma rede, pra simular o
   pessoal de MKT) — deve carregar a tela de login.
2. Loga com `consultor@rhanalytics.dev` (senha que você já usa).
3. Abre o DevTools (F12) → aba Network → confirma que as chamadas de API vão para
   `http://SEU_IP_AQUI:8080/api/...` e voltam com sucesso (sem erro de CORS).
4. Dá F5 numa tela interna tipo `/empresas` — não pode dar 404 (confirma que o `try_files`
   do Nginx está funcionando).
5. Manda o link `http://SEU_IP_AQUI` pro time de MKT.

## Antes de virar produção

Quando isso for além de demo interna, revisitar:

- `JWT_SECRET`: gerar um valor aleatório forte (32+ bytes) e colocar no `.env` — hoje está
  usando o valor de exemplo do `application.yml`.
- `DB_PASSWORD`: trocar a senha padrão `postgres` por uma senha real.
- HTTPS: hoje é HTTP puro, tudo em texto claro (login incluso) — inaceitável para internet
  aberta, mesmo em rede interna é bom evitar.
- Backup do banco Postgres.
- Se quiser habilitar geração de relatório por IA nesse servidor, preencher
  `OPENAI_API_KEY` ou `ANTHROPIC_API_KEY` no `.env` (ver `03-backend/.env.example`).
