package yinger.model

final class Farmer(u: String, p: String, val farmName: String)
  extends User(u, p, Role.Farmer)
