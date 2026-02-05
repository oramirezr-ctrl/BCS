/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.core.exceptions.BcException;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.CustomerCdpResponse;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.LvpXtendData;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GetCustomerInfoRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  30 */     OperatorSession session = (OperatorSession)context.get("session");
/*  31 */     Transaction tx = session.getSerializedTransaction().getTransaction();
/*     */     
/*  33 */     if (tx == null) {
/*  34 */       return null;
/*     */     }
/*     */     
/*  37 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)tx;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  47 */     boolean isInvalidCustomerTelephone = (ticketLiverpool.getCustomerCdpResponse() != null && context.getBoolean("isInvalidCustomerTelephone", Boolean.FALSE).booleanValue());
/*     */     
/*  49 */     if (ticketLiverpool.getCustomerCdpResponse() != null && ticketLiverpool
/*  50 */       .isTransactionXtend()) {
/*  51 */       buildXtendData(ticketLiverpool);
/*     */     }
/*     */     
/*  54 */     if (ticketLiverpool.getCustomerCdpResponse() != null && ticketLiverpool
/*  55 */       .getCustomerCdpResponse().getNumerCelular() != null) {
/*  56 */       String customerPhoneAux = cleanCustomerPhone(ticketLiverpool.getCustomerCdpResponse().getNumerCelular());
/*  57 */       context.put("customerPhone", customerPhoneAux);
/*     */     } 
/*     */     
/*  60 */     String customerPhone = null;
/*     */     
/*  62 */     if (context.get("customerPhone") instanceof String) {
/*  63 */       customerPhone = (String)context.get("customerPhone");
/*     */     } else {
/*  65 */       context.remove("customerPhone");
/*     */     } 
/*  67 */     validateCustomerphone(context);
/*     */     
/*  69 */     Map tarjetasMapRescate = ticketLiverpool.getTarjetasMap();
/*  70 */     if (tarjetasMapRescate == null && context.get("transaction") != null && context
/*  71 */       .get("transaction") instanceof TicketLiverpool) {
/*  72 */       tarjetasMapRescate = ((TicketLiverpool)context.get("transaction")).getTarjetasMap();
/*     */     }
/*  74 */     if ((ticketLiverpool.getCustomerCdpResponse() == null || ticketLiverpool
/*  75 */       .getCustomerCdpResponse().getIdTicketElectronico() == null || 
/*  76 */       StringUtils.isEmpty(ticketLiverpool.getCustomerCdpResponse().getIdTicketElectronico())) && tarjetasMapRescate != null && 
/*     */       
/*  78 */       !ticketLiverpool.hasGravityCustomer()) {
/*  79 */       Map tarjetasMap = tarjetasMapRescate;
/*  80 */       Iterator itValues = tarjetasMap.values().iterator();
/*  81 */       while (itValues.hasNext()) {
/*  82 */         List list = itValues.next();
/*  83 */         if (list != null && !list.isEmpty()) {
/*  84 */           Iterator itList = list.iterator();
/*  85 */           while (itList.hasNext()) {
/*  86 */             CustomerCdpResponse c = itList.next();
/*  87 */             if (c != null && c.isRequiresUpdate() && 
/*  88 */               StringUtils.isNotEmpty(c.getIdTicketElectronico()) && 
/*  89 */               !"0".equals(c.getIdTicketElectronico().trim())) {
/*  90 */               ticketLiverpool.setCustomerCdpResponse(c);
/*  91 */               context.put("actualizarDatos", Boolean.TRUE);
/*  92 */               session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */               break;
/*     */             } 
/*     */           } 
/*  96 */           if (ticketLiverpool.getCustomerCdpResponse() != null && 
/*  97 */             StringUtils.isNotEmpty(ticketLiverpool.getCustomerCdpResponse().getIdTicketElectronico())) {
/*     */             break;
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 106 */     boolean clienteExiste = (ticketLiverpool.getCustomerCdpResponse() != null && StringUtils.isNotEmpty(ticketLiverpool.getCustomerCdpResponse().getIdTicketElectronico()) && !"0".equals(ticketLiverpool.getCustomerCdpResponse().getIdTicketElectronico().trim()));
/* 107 */     boolean datosInvalidos = (clienteExiste && ticketLiverpool.getCustomerCdpResponse().isRequiresUpdate());
/* 108 */     if (datosInvalidos) {
/* 109 */       ticketLiverpool.setRealizoBusquedaCliente(true);
/* 110 */       context.put("actualizarDatos", Boolean.TRUE);
/* 111 */       session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/* 112 */       return null;
/*     */     } 
/* 114 */     if (customerPhone == null && (ticketLiverpool
/* 115 */       .getCustomerCdpResponse() == null || (ticketLiverpool
/* 116 */       .getCustomerCdpResponse() != null && (ticketLiverpool
/* 117 */       .getCustomerCdpResponse().getIdTicketElectronico() == null || 
/* 118 */       StringUtils.isEmpty(ticketLiverpool.getCustomerCdpResponse().getIdTicketElectronico())))) && 
/* 119 */       !Boolean.TRUE.equals(context.get("actualizarDatos"))) {
/*     */       
/* 121 */       ticketLiverpool.setRealizoBusquedaCliente(false);
/* 122 */       createFieldRequestSearchCustomerInfo(session, customerPhone, context);
/*     */     } 
/*     */     
/* 125 */     boolean lanzaBusqueda = false;
/*     */     
/* 127 */     String customerEmail = null;
/* 128 */     if (context.get("cdpCustomerEmail") instanceof String) {
/* 129 */       customerEmail = (String)context.get("cdpCustomerEmail");
/*     */     }
/*     */     
/* 132 */     if (StringUtils.isNotEmpty(customerPhone)) {
/* 133 */       if (!isInvalidCustomerTelephone) {
/* 134 */         int errorCode = validateCustomerPhone(customerPhone);
/* 135 */         if (errorCode > 0) {
/* 136 */           createBcException("customerPhone", errorCode);
/*     */         }
/*     */       } 
/* 139 */       lanzaBusqueda = true;
/*     */     }
/* 141 */     else if (StringUtils.isNotEmpty(customerEmail) && Util.validateMail(customerEmail)) {
/* 142 */       lanzaBusqueda = true;
/*     */     } 
/*     */     
/* 145 */     if (lanzaBusqueda && (
/* 146 */       !ticketLiverpool.isRealizoBusquedaCliente() || Boolean.TRUE
/* 147 */       .equals(context.getBoolean("searchCustomerAgain", Boolean.FALSE)))) {
/*     */       
/* 149 */       ticketLiverpool.setRealizoBusquedaCliente(true);
/*     */       
/* 151 */       if (ticketLiverpool.getCustomerCdpResponse() == null || 
/* 152 */         StringUtils.isEmpty(ticketLiverpool.getCustomerCdpResponse().getIdTicketElectronico())) {
/*     */         
/* 154 */         if (Util.isBusquedaPorTelefonoOEmail(context)) {
/* 155 */           Integer requestType = new Integer(45);
/* 156 */           context.put("eicRequestType", requestType);
/* 157 */           context.put("searchCustomerAgain", Boolean.FALSE);
/*     */         } else {
/* 159 */           return null;
/*     */         }
/*     */       
/* 162 */       } else if (ticketLiverpool.getCustomerCdpResponse() != null && ticketLiverpool
/* 163 */         .getCustomerCdpResponse().getIdTicketElectronico() != null && 
/* 164 */         !ticketLiverpool.getCustomerCdpResponse().isRequiresUpdate()) {
/* 165 */         ticketLiverpool.setNewCustomer(false);
/*     */       } 
/*     */     } 
/*     */     
/* 169 */     return null;
/*     */   }
/*     */   
/*     */   private void buildXtendData(TicketLiverpool ticketLiverpool) {
/* 173 */     CustomerCdpResponse customer = ticketLiverpool.getCustomerCdpResponse();
/* 174 */     LvpXtendData xtendData = ticketLiverpool.getLvpXtendData();
/*     */     
/* 176 */     xtendData.setName(customer.getNombre());
/* 177 */     xtendData.setSurname(customer.getApellidoPaterno());
/* 178 */     xtendData.setMotherSurname(customer.getApellidoMaterno());
/* 179 */     xtendData.setEmail(customer.getEmail());
/* 180 */     xtendData.setPhone(customer.getNumerCelular());
/* 181 */     xtendData.setClientId(customer.getIdCliente());
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private String cleanCustomerPhone(String customerPhone) {
/* 188 */     customerPhone = customerPhone.replaceAll("\\D", "");
/* 189 */     int errorCode = validateCustomerPhone(customerPhone);
/* 190 */     if (errorCode > 0) {
/* 191 */       customerPhone = "";
/*     */     }
/* 193 */     return customerPhone;
/*     */   }
/*     */   
/*     */   private int validateCustomerPhone(String customerPhone) {
/* 197 */     int errorCode = -1;
/* 198 */     if (!Util.validateSpaceNumeric(customerPhone) || !StringUtils.isNumeric(customerPhone)) {
/* 199 */       errorCode = 11258;
/* 200 */     } else if (customerPhone.length() != 10) {
/* 201 */       errorCode = 11249;
/*     */     } 
/*     */     
/* 204 */     return errorCode;
/*     */   }
/*     */   
/*     */   private void createBcException(String field, int exceptionKey) {
/* 208 */     BcException e = BcBusinessExceptionFactory.create(exceptionKey);
/* 209 */     e.setContextString(field);
/* 210 */     throw e;
/*     */   }
/*     */ 
/*     */   
/*     */   private void createFieldRequestSearchCustomerInfo(OperatorSession session, String customerPhone, Context context) {
/* 215 */     FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("customerPhone", "alphanumeric", "customerPhone", "busquedaCliente");
/*     */     
/* 217 */     fieldRequest.putAdditionalInformation("isAcceptedInvitation", context.get("isAcceptedInvitation"));
/* 218 */     session.addFieldRequest((FieldRequest)fieldRequest);
/*     */ 
/*     */     
/* 221 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 222 */     ticket.setVale(context.getBoolean("isVale", Boolean.FALSE));
/*     */     
/* 224 */     throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */   }
/*     */   
/*     */   private void validateCustomerphone(Context context) {
/* 228 */     String phone = (String)context.get("customerPhone");
/* 229 */     if (phone != null && phone.equals(""))
/* 230 */       throw BcBusinessExceptionFactory.create(11258); 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\GetCustomerInfoRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */