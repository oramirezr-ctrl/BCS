/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.core.exceptions.BcException;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcAdditionalDataListRequiredException;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.representations.CheckBoxListData;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.FormatUtilsLiverpool;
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
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateCardRegistrationRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  33 */   private static final Logger logger = Logger.getLogger(ValidateCardRegistrationRule.class);
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  37 */     OperatorSession session = (OperatorSession)context.get("session");
/*  38 */     Transaction tx = session.getSerializedTransaction().getTransaction();
/*     */     
/*  40 */     if (tx == null) {
/*  41 */       return null;
/*     */     }
/*     */     
/*  44 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)tx;
/*     */     
/*  46 */     List tarjetas = new ArrayList();
/*     */     
/*  48 */     List registrosCdpResp = new ArrayList();
/*     */     
/*  50 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*     */     
/*  52 */     boolean isRest = (Util.isWebTerminal(context, terminalDao) || Util.isMobileTerminal(context, terminalDao));
/*     */     
/*  54 */     List items = new ArrayList();
/*  55 */     if (ticketLiverpool.getTarjetasMap() == null && context
/*  56 */       .get("opcionAltaTarjeta") == null) {
/*  57 */       return null;
/*     */     }
/*  59 */     if (context.getBool("altaCliente") && context
/*  60 */       .get("registroTarjeta") != null && context
/*  61 */       .get("customerCurrentMail") != null) {
/*  62 */       return null;
/*     */     }
/*     */ 
/*     */     
/*  66 */     if (isRest && ticketLiverpool
/*  67 */       .get("registroTarjeta") != null && ((Boolean)ticketLiverpool
/*  68 */       .get("registroTarjeta")).booleanValue()) {
/*  69 */       return null;
/*     */     }
/*     */ 
/*     */     
/*  73 */     if (ticketLiverpool.getTarjetasMap() != null) {
/*  74 */       logger.debug("Si traemos tarjetas....");
/*  75 */       Iterator iterator = ticketLiverpool.getTarjetasMap().entrySet().iterator();
/*  76 */       int code = 0;
/*  77 */       while (iterator.hasNext()) {
/*  78 */         Map.Entry entry = iterator.next();
/*     */         
/*  80 */         List customerList = (List)entry.getValue();
/*  81 */         String mail = "";
/*  82 */         String cardNumber = "";
/*     */         
/*  84 */         if (customerList != null) {
/*  85 */           CustomerCdpResponse customerCdpResponse = customerList.get(0);
/*  86 */           if (customerCdpResponse.getCorreoElectronico() != null) {
/*  87 */             mail = customerCdpResponse.getCorreoElectronico();
/*     */           }
/*  89 */           cardNumber = customerCdpResponse.getTerminacionTarjeta();
/*  90 */           registrosCdpResp.add(customerCdpResponse);
/*  91 */           logger.debug("Terminacion tarejta: " + FormatUtilsLiverpool.maskAccount(cardNumber));
/*  92 */           logger.debug("Mail...: " + mail);
/*     */         } 
/*     */         
/*  95 */         CheckBoxListData checkBoxListData = new CheckBoxListData();
/*  96 */         checkBoxListData.setCode("" + code++);
/*     */         
/*  98 */         checkBoxListData.setDescription(cardNumber + " " + mail);
/*  99 */         items.add(cardNumber + " " + mail);
/* 100 */         tarjetas.add(checkBoxListData);
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 105 */     logger.debug("Tarjetas: " + tarjetas.size());
/* 106 */     if (tarjetas.size() == 1) {
/* 107 */       CustomerCdpResponse customerCdpResponse = registrosCdpResp.get(0);
/* 108 */       logger.debug("Account1: " + customerCdpResponse.getAccount());
/* 109 */       customerCdpResponse.setRegistroTarjeta(true);
/*     */       
/* 111 */       ticketLiverpool.setCustomerCdpResponse(customerCdpResponse);
/*     */ 
/*     */       
/* 114 */       if (isRest) {
/* 115 */         ticketLiverpool.set("registroTarjeta", new Boolean(true));
/*     */       }
/*     */       
/* 118 */       session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/* 119 */       return null;
/*     */     } 
/*     */     
/* 122 */     Integer registroSeleccionado = null;
/* 123 */     if (context.get("registroTarjeta") != null)
/*     */     {
/* 125 */       if (context.get("registroTarjeta") instanceof String) {
/* 126 */         String seleccion = (String)context.get("registroTarjeta");
/* 127 */         registroSeleccionado = StringUtils.isNotEmpty(seleccion) ? new Integer(seleccion) : null;
/* 128 */       } else if (context.get("registroTarjeta") instanceof Integer) {
/* 129 */         registroSeleccionado = (Integer)context.get("registroTarjeta");
/*     */       } 
/*     */     }
/* 132 */     if (registroSeleccionado != null && !registrosCdpResp.isEmpty()) {
/*     */       
/* 134 */       CustomerCdpResponse customerCdpResponse = registrosCdpResp.get(registroSeleccionado.intValue());
/* 135 */       String opcion = (String)context.get("opcionAltaTarjeta");
/*     */       
/* 137 */       if (StringUtils.isNotEmpty(opcion)) {
/* 138 */         if ("nuevo".equalsIgnoreCase(opcion)) {
/* 139 */           if (customerCdpResponse.getCorreoElectronico() != null) {
/* 140 */             createBcException("registroTarjeta", 11495);
/*     */           } else {
/*     */             
/* 143 */             context.put("altaCliente", Boolean.TRUE);
/* 144 */             context.put("busquedaCliente", Boolean.FALSE);
/*     */           } 
/* 146 */         } else if ("agregar".equalsIgnoreCase(opcion)) {
/* 147 */           if (customerCdpResponse.getCorreoElectronico() != null) {
/* 148 */             createBcException("registroTarjeta", 11495);
/*     */           } else {
/*     */             
/* 151 */             ticketLiverpool.setTarjetasMap(null);
/*     */           } 
/* 153 */         } else if ("enviar".equalsIgnoreCase(opcion)) {
/* 154 */           if (customerCdpResponse.getCorreoElectronico() == null) {
/* 155 */             createBcException("registroTarjeta", 11494);
/*     */           } else {
/*     */             
/* 158 */             ticketLiverpool.setNewCustomer(false);
/*     */           } 
/*     */         } 
/*     */       }
/*     */ 
/*     */ 
/*     */       
/* 165 */       customerCdpResponse.setRegistroTarjeta(true);
/* 166 */       ticketLiverpool.setCustomerCdpResponse(customerCdpResponse);
/*     */ 
/*     */       
/* 169 */       if (isRest) {
/* 170 */         ticketLiverpool.set("registroTarjeta", new Boolean(true));
/*     */       }
/*     */ 
/*     */       
/* 174 */       session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/* 175 */       return null;
/*     */     } 
/*     */ 
/*     */     
/* 179 */     FieldRequest fieldRequest = new FieldRequest("registroTarjeta", "integer");
/* 180 */     fieldRequest.putAdditionalInformation("labelTitle", Messages.get("label.required.registroTarjeta"));
/* 181 */     fieldRequest.putAdditionalInformation("isAcceptedInvitation", context.get("isAcceptedInvitation"));
/* 182 */     throw new BcAdditionalDataListRequiredException(items, fieldRequest);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void createBcException(String field, int exceptionKey) {
/* 188 */     BcException e = BcBusinessExceptionFactory.create(exceptionKey);
/* 189 */     e.setContextString(field);
/* 190 */     throw e;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateCardRegistrationRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */