<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Supervisión de pedidos</title>
    <c:url var="cssUrl" value="/assets/css/app.css"/>
    <link rel="stylesheet" href="${cssUrl}">
</head>
<body>
<main class="contenedor">
    <header class="cabecera">
        <div>
            <p class="eyebrow">Supervisión y trazabilidad</p>
            <h1>Revisión de pedidos</h1>
            <p class="subtitulo">Las revisiones se registran mediante el API Gateway.</p>
        </div>
        <c:url var="logoutUrl" value="/logout"/>
        <form method="post" action="${logoutUrl}">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <button type="submit">Cerrar sesión</button>
        </form>
    </header>

    <section class="tarjeta">
        <c:if test="${not empty error}">
            <div class="alerta error"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${not empty param.revisado}">
            <div class="alerta exito">Pedido #<c:out value="${param.revisado}"/> revisado correctamente.</div>
        </c:if>
        <h2>Resumen</h2>
        <c:if test="${not empty estadisticas}">
            <p>
                Total: <c:out value="${estadisticas.totalPedidos}"/> ·
                Revisados: <c:out value="${estadisticas.totalRevisados}"/> ·
                Pendientes: <c:out value="${estadisticas.totalPendientes}"/> ·
                Avance:
                <fmt:formatNumber value="${estadisticas.porcentajeRevisado}" minFractionDigits="2" maxFractionDigits="2"/>%
            </p>
        </c:if>
    </section>

    <section class="tarjeta">
        <h2>Pedidos</h2>
        <div class="tabla-scroll">
            <table>
                <thead>
                <tr>
                    <th>ID</th><th>Estado</th><th>Cliente</th><th>Producto</th>
                    <th>Total</th><th>Observación</th><th>Acción</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="pedido" items="${pedidos}">
                    <tr>
                        <td><c:out value="${pedido.pedidoId}"/></td>
                        <td><c:out value="${pedido.revisado ? 'Revisado' : 'Pendiente'}"/></td>
                        <td><c:out value="${pedido.cliente}"/></td>
                        <td><c:out value="${pedido.productoCodigo}"/></td>
                        <td>S/ <fmt:formatNumber value="${pedido.total}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td><c:out value="${pedido.observacion}"/></td>
                        <td>
                            <c:if test="${not pedido.revisado}">
                                <c:url var="revisarUrl" value="/supervision/pedidos/${pedido.pedidoId}/revisar"/>
                                <form method="post" action="${revisarUrl}">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                    <label>
                                        Observación
                                        <input name="observacion" maxlength="500" required>
                                    </label>
                                    <button type="submit">Revisar</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty pedidos}">
                    <tr><td colspan="7" class="sin-datos">No hay pedidos para mostrar.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
