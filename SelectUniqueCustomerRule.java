/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcAdditionalDataListRequiredException;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.CustomerCdpResponse;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ public class SelectUniqueCustomerRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  23 */   private static final Logger logger = Logger.getLogger(SelectUniqueCustomerRule.class);
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  27 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/*  29 */     Transaction tx = session.getSerializedTransaction().getTransaction();
/*     */     
/*  31 */     if (tx == null) {
/*  32 */       logger.error("Error - No existe transacción.");
/*  33 */       return null;
/*     */     } 
/*     */     
/*  36 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)tx;
/*  37 */     List registros = new ArrayList();
/*     */     
/*  39 */     List registrosCdpResp = new ArrayList();
/*     */     
/*  41 */     if (!ticketLiverpool.isGravty() && 
/*  42 */       !ticketLiverpool.hasGravityCustomer()) {
/*     */       
/*  44 */       logger.debug("buscamos cliente....");
/*     */       
/*  46 */       if (context.getBoolean("searchCustomerAgain", Boolean.FALSE).booleanValue()) {
/*  47 */         logger.debug("nuleamos objeto cdpresponse..");
/*  48 */         ticketLiverpool.setCustomerCdpResponse(null);
/*  49 */         ticketLiverpool.setClientesList(null);
/*  50 */       } else if (context.get("reBusquedaCliente") == null) {
/*  51 */         if ((ticketLiverpool.getTarjetasMap() != null && ticketLiverpool.getTarjetasMap().isEmpty() && ticketLiverpool
/*  52 */           .getCustomerCdpResponse() != null && ticketLiverpool
/*  53 */           .getCustomerCdpResponse().getCorreoElectronico() != null) || (context
/*  54 */           .getBool("altaCliente") && ticketLiverpool
/*  55 */           .getCustomerCdpResponse() != null && 
/*  56 */           StringUtils.isEmpty(ticketLiverpool.getCustomerCdpResponse().getIdTicketElectronico())) || (context
/*  57 */           .getBool("busquedaCliente") && 
/*  58 */           !ticketLiverpool.isRealizoBusquedaCliente()) || (context.getBool("actualizarDatos") && ticketLiverpool
/*  59 */           .getCustomerCdpResponse() != null && 
/*  60 */           !StringUtils.isEmpty(ticketLiverpool.getCustomerCdpResponse().getIdTicketElectronico()))) {
/*  61 */           return null;
/*     */         }
/*     */       }
/*  64 */       else if (context.getBool("reBusquedaCliente")) {
/*  65 */         logger.debug("rebusqueda cliente...");
/*  66 */         ticketLiverpool.setCustomerCdpResponse(null);
/*  67 */         ticketLiverpool.setRealizoBusquedaCliente(true);
/*     */       } 
/*     */ 
/*     */       
/*  71 */       logger.debug("tarjetas map: " + ticketLiverpool.getTarjetasMap());
/*  72 */       logger.debug("is realizoBusueda: " + ticketLiverpool.isRealizoBusquedaCliente());
/*     */       
/*  74 */       if (ticketLiverpool.getTarjetasMap() != null && !ticketLiverpool.isRealizoBusquedaCliente()) {
/*     */         
/*  76 */         logger.debug("buscamos tarjetas..");
/*  77 */         Iterator iterator = ticketLiverpool.getTarjetasMap().entrySet().iterator();
/*     */         
/*  79 */         while (iterator.hasNext()) {
/*  80 */           Map.Entry entry = iterator.next();
/*  81 */           List list = (List)entry.getValue();
/*  82 */           Iterator it = list.iterator();
/*  83 */           while (it.hasNext()) {
/*  84 */             CustomerCdpResponse customerCdpResponse = it.next();
/*     */             
/*  86 */             if (customerCdpResponse.getCorreoElectronico() != null) {
/*  87 */               registros.add(customerCdpResponse.getNombre() + " " + customerCdpResponse.getNumerCelular() + " " + customerCdpResponse.getCorreoElectronico());
/*  88 */               registrosCdpResp.add(customerCdpResponse);
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/*  95 */     List customerList = ticketLiverpool.getClientesList();
/*  96 */     if (customerList != null) {
/*  97 */       logger.debug("customerList..." + customerList.size());
/*  98 */       Iterator it = customerList.iterator();
/*  99 */       while (it.hasNext()) {
/* 100 */         CustomerCdpResponse customerCdpResponse = it.next();
/* 101 */         String name = (customerCdpResponse.getNombre() != null) ? customerCdpResponse.getNombre() : "";
/* 102 */         registros.add(name);
/*     */         
/* 104 */         registrosCdpResp.add(customerCdpResponse);
/*     */       } 
/*     */     } 
/* 107 */     if (ticketLiverpool.isGravty() && ticketLiverpool.hasGravityCustomer()) {
/* 108 */       CustomerCdpResponse customerCdpResponse = ticketLiverpool.getCustomerCdpResponse();
/* 109 */       String name = (customerCdpResponse.getNombre() != null) ? customerCdpResponse.getNombre() : "";
/* 110 */       String phone = (customerCdpResponse.getNumerCelular() != null) ? customerCdpResponse.getNumerCelular() : "";
/* 111 */       String email = (customerCdpResponse.getCorreoElectronico() != null) ? customerCdpResponse.getCorreoElectronico() : "";
/* 112 */       registros.add(name + " " + phone + " " + email);
/* 113 */       registrosCdpResp.add(customerCdpResponse);
/*     */     } 
/*     */     
/* 116 */     logger.error("Se encontraron " + registros.size() + " registros.");
/*     */     
/* 118 */     if (registros.size() <= 0) {
/* 119 */       return null;
/*     */     }
/*     */     
/* 122 */     Object seleccion = context.get("registros");
/*     */     
/* 124 */     Integer registroSeleccionado = (Integer)seleccion;
/*     */     
/* 126 */     if (registros.size() == 1) {
/* 127 */       registroSeleccionado = new Integer(0);
/*     */     }
/*     */     
/* 130 */     if (registroSeleccionado != null) {
/* 131 */       CustomerCdpResponse customerCdpResponse = registrosCdpResp.get(registroSeleccionado.intValue());
/* 132 */       String idTicketElectronico = customerCdpResponse.getIdTicketElectronico();
/* 133 */       if (!ticketLiverpool.hasGravityCustomer() && idTicketElectronico != null && customerCdpResponse.isRequiresUpdate()) {
/* 134 */         context.put("altaCliente", Boolean.TRUE);
/* 135 */         ticketLiverpool.setNewCustomer(true);
/*     */       } 
/*     */       
/* 138 */       logger.error("Asociamos la tarjeta seleccionada con el registro de cliente seleccionado.");
/* 139 */       if (ticketLiverpool.getCustomerCdpResponse() != null && ticketLiverpool
/* 140 */         .getCustomerCdpResponse().getTerminacionTarjeta() != null) {
/* 141 */         customerCdpResponse.setTerminacionTarjeta(ticketLiverpool.getCustomerCdpResponse().getTerminacionTarjeta());
/* 142 */         customerCdpResponse.setRegistroTarjeta(true);
/*     */ 
/*     */         
/* 145 */         if (customerCdpResponse.getAccount() == null) {
/* 146 */           customerCdpResponse.setAccount(ticketLiverpool.getCustomerCdpResponse().getAccount());
/* 147 */           customerCdpResponse.setTipoFormaPago(ticketLiverpool.getCustomerCdpResponse().getTipoFormaPago());
/*     */         } 
/* 149 */         if (!Util.isBusquedaPorTelefonoOEmail(context)) {
/* 150 */           return null;
/*     */         }
/* 152 */         if (customerCdpResponse.getCardType() == null) {
/* 153 */           customerCdpResponse.setCardType(ticketLiverpool.getCustomerCdpResponse().getCardType());
/*     */         }
/*     */       } 
/*     */       
/* 157 */       if (customerCdpResponse.getNombre() != null) {
/* 158 */         context.put("customerName", customerCdpResponse.getNombre());
/*     */       }
/* 160 */       if (customerCdpResponse.getApellidoPaterno() != null) {
/* 161 */         context.put("customerFatherSurname", customerCdpResponse.getApellidoPaterno());
/*     */       }
/* 163 */       if (customerCdpResponse.getApellidoMaterno() != null) {
/* 164 */         context.put("customerMotherSurname", customerCdpResponse.getApellidoMaterno());
/*     */       }
/* 166 */       if (customerCdpResponse.getCorreoElectronico() != null) {
/* 167 */         context.put("customerCurrentMail", customerCdpResponse.getCorreoElectronico());
/*     */       }
/* 169 */       if (customerCdpResponse.getNumerCelular() != null) {
/* 170 */         context.put("customerCurrentPhone", customerCdpResponse.getNumerCelular());
/*     */       }
/* 172 */       String emailTD = customerCdpResponse.getEmailTicketElectronico();
/* 173 */       if (emailTD == null || emailTD.trim().length() == 0) {
/* 174 */         String correo = customerCdpResponse.getCorreoElectronico();
/* 175 */         if (correo != null && correo.trim().length() > 0) {
/* 176 */           customerCdpResponse.setEmailTicketElectronico(correo.trim());
/*     */         }
/*     */       } 
/*     */       
/* 180 */       ticketLiverpool.setCustomerCdpResponse(customerCdpResponse);
/* 181 */       session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/* 182 */       logger.error("Registro guardado para actualización de datos " + customerCdpResponse.toString());
/* 183 */       return null;
/*     */     } 
/* 185 */     if (context.get("customerPhone") == null) {
/* 186 */       return null;
/*     */     }
/*     */ 
/*     */     
/* 190 */     throw new BcAdditionalDataListRequiredException(registros, new FieldRequest("registros", "integer"));
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\SelectUniqueCustomerRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */