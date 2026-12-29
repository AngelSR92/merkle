euro = env.ref("base.EUR")
euro.active = True
env.company.write({
    "name": "Merkle",
    "country_id": env.ref("base.es").id,
    "currency_id": euro.id,
})
env.ref("base.user_admin").write({"lang": "es_ES", "tz": "Europe/Madrid"})
env.cr.commit()
print("Empresa configurada:", env.company.name, env.company.country_id.code, env.company.currency_id.name)
