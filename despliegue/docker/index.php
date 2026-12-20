<?php
$db = new mysqli(getenv('DB_HOST') ?: 'localhost', 'sise_app', 'SiseApp2026', 'sise');
$ok = !$db->connect_error;
?><!DOCTYPE html><html lang="es"><head><meta charset="utf-8"><title>SISE</title>
<style>body{font-family:Arial;margin:40px;background:#f4f8f1}h1{color:#2E8B00}table{border-collapse:collapse}td,th{border:1px solid #999;padding:6px 12px}th{background:#E2EFDA}</style></head><body>
<h1>SISE - Sistema Integrador de Servicios Empresariales</h1>
<p>Servidor: <b><?= gethostname() ?></b> | Apache + PHP <?= phpversion() ?> | MySQL: <b><?= $ok ? 'conectado (' . $db->server_info . ')' : 'error' ?></b></p>
<h2>Aprendices registrados</h2><table><tr><th>ID</th><th>Nombre</th><th>Apellido</th><th>Email</th></tr>
<?php if ($ok) foreach ($db->query('SELECT * FROM aprendiz') as $r) echo "<tr><td>{$r['idapr']}</td><td>{$r['nombre']}</td><td>{$r['apellido']}</td><td>{$r['email']}</td></tr>"; ?>
</table></body></html>
