# Spenn

![Bygg og deploy](https://github.com/navikt/helse-spenn/workflows/Bygg%20og%20deploy/badge.svg)

Sender utbetalinger fra Spleis til Oppdrag, simulerer utbetalinger og avstemmer det som er sendt mot Oppdrag.

## Apper

| App | Modul | Hva den gjør |
|---|---|---|
| spenn | [spenn-selve](spenn-selve) | Svarer på behov om utbetaling og feriepengeutbetaling, og holder oversikt over oppdragene |
| spenn-mq | [spenn-mq](spenn-mq) | Sender oppdragene til Oppdrag over MQ og tar imot kvitteringene |
| spenn-avstemming | [spenn-avstemming](spenn-avstemming) | Avstemmer oppdragene mot Oppdrag én gang i døgnet |
| spenn-simulering | [spenn-simulering](spenn-simulering) | Svarer på behov om simulering |
| spenn-simulering-api | [spenn-simulering-api](spenn-simulering-api) | Kjører i FSS og simulerer utbetalinger mot Oppdrag for spenn-simulering |
| spenn-opprydding-dev | [spenn-opprydding-dev](spenn-opprydding-dev) | Sletter oppdragene til testpersoner i dev |

## Integrasjoner

### spenn

- **Mottar** behov om utbetaling og feriepengeutbetaling fra Spleis på rapiden.
- **Sender** oppdragene videre på rapiden til spenn-mq og spenn-avstemming.
- **Svarer** Spleis på rapiden med status for utbetalingen når Oppdrag har kvittert.

### spenn-mq

- **Mottar** oppdrag fra spenn på rapiden.
- **Sender** oppdragene til Oppdrag over MQ.
- **Mottar** kvitteringer fra Oppdrag over MQ og sender status for transaksjonen på rapiden.

### spenn-avstemming

- **Mottar** oppdrag og status for transaksjonene på rapiden og lagrer dem.
- **Sender** avstemmingsdata til Oppdrag over MQ hver dag klokka ni, når Sprute melder at klokka er ni. Avstemmingen kan også startes manuelt med en melding på rapiden.
- **Sender** en oppsummering av avstemmingen på rapiden. Spammer leser den.

### spenn-simulering og spenn-simulering-api

- **Mottar** behov om simulering fra Spleis på rapiden.
- **Henter** simuleringen fra Oppdrag gjennom spenn-simulering-api, som kjører i FSS.
- **Svarer** med løsningen på rapiden.

### spenn-opprydding-dev

Kjører bare i dev.

- **Mottar** beskjed fra rapiden når en testperson skal slettes.
- **Sletter** oppdragene til personen i databasen til spenn.

## Flyt for en utbetaling

```mermaid
sequenceDiagram
    participant spleis
    participant spenn
    participant rapid
    participant spenn-avstemming   
    participant spenn-mq
    participant OS (MQ)
    
    spleis->>rapid: sender behov om utbetaling
    rapid->>spenn: lager nytt oppdrag, eller eksisterende kan sendes på nytt
    spenn->>rapid: sender MOTTATT på utbetalingsbehov
    spenn->>rapid: sender melding om at 'oppdrag til utbetaling'
    rapid->>spenn-avstemming: lager nytt oppdrag fra 'oppdrag til utbetaling'
    rapid->>spenn-mq: får melding om 'oppdrag til utbetaling'
    spenn-mq->> OS (MQ): sender oppdraget på MQ
    spenn-mq->>rapid: sender OVERFØRT på 'oppdrag til utbetaling'
    rapid->>spenn-avstemming: registrerer MANGLER_KVITTERING på oppdraget
    rapid->>spenn: videreformidler OVERFØRT på utbetalingsbehovet
    OS (MQ)->>spenn-mq: mottar kvittering fra OS
    spenn-mq->>rapid: sender transaksjon_status
    rapid->>spenn-avstemming: leser transaksjon_status og oppdaterer oppdraget i db
    rapid->>spenn: videreformidler status fra kvitteringen på utbetalingsbehovet
    rapid->>spleis: utbetalingsbehovet leses inn
    
```

## Hvorfor Spenn?

Spenn heter spenn fordi det er en tjeneste som 100% bryr seg om penger. Spenn.

## Henvendelser

Spørsmål knyttet til koden eller prosjektet kan stilles som issues her på GitHub.

### For NAV-ansatte

Interne henvendelser kan sendes via Slack i kanalen [#sykepenger-værsågod](https://nav-it.slack.com/archives/C019637N90X).
