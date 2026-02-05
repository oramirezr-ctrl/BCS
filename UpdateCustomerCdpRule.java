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
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.CustomerCdpResponse;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.LvpXtendData;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class UpdateCustomerCdpRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  31 */   private static final Logger logger = Logger.getLogger(UpdateCustomerCdpRule.class);
/*     */   
/*     */   private static final String prefixTittle = "title.";
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  37 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/*  39 */     Transaction tx = session.getSerializedTransaction().getTransaction();
/*     */     
/*  41 */     if (tx == null) {
/*  42 */       logger.debug("Error - No existe transacción.");
/*  43 */       return null;
/*     */     } 
/*     */     
/*  46 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)tx;
/*     */     
/*  48 */     logger.debug("context.getBool(ContextKeysLiverpool.ACTUALIZAR_DATOS):" + context.getBool("actualizarDatos"));
/*     */     
/*  50 */     if (ticketLiverpool.getCustomerCdpResponse() != null && ticketLiverpool
/*  51 */       .isTransactionXtend()) {
/*  52 */       buildXtendData(ticketLiverpool);
/*     */     }
/*     */ 
/*     */     
/*  56 */     if (context.getBool("actualizarDatos")) {
/*  57 */       processActualizarDatos(ticketLiverpool, context, session);
/*  58 */       logger.debug("# Agrega al contexto la clave CDP_UPDATE_CLIENTE para la ejecucion del servicio updateCliente");
/*     */       
/*  60 */       context.put("eicRequestType", new Integer(48));
/*  61 */       return null;
/*     */     } 
/*     */ 
/*     */     
/*  65 */     if (ticketLiverpool.getCustomerCdpResponse() != null) {
/*  66 */       logger.debug("Cliente existente.");
/*  67 */       if (ticketLiverpool.getCustomerCdpResponse().isRegistroTarjeta() && ticketLiverpool
/*  68 */         .getCustomerCdpResponse().isRequiresUpdate()) {
/*  69 */         logger.debug("Consumir actualizacion de datos.");
/*  70 */         context.put("eicRequestType", new Integer(48));
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/*  75 */     return null;
/*     */   }
/*     */   
/*     */   private void buildXtendData(TicketLiverpool ticketLiverpool) {
/*  79 */     CustomerCdpResponse customer = ticketLiverpool.getCustomerCdpResponse();
/*  80 */     LvpXtendData xtendData = ticketLiverpool.getLvpXtendData();
/*     */     
/*  82 */     xtendData.setName(customer.getNombre());
/*  83 */     xtendData.setSurname(customer.getApellidoPaterno());
/*  84 */     xtendData.setMotherSurname(customer.getApellidoMaterno());
/*  85 */     xtendData.setEmail(customer.getEmail());
/*  86 */     xtendData.setPhone(customer.getNumerCelular());
/*  87 */     xtendData.setClientId(customer.getIdCliente());
/*     */   }
/*     */   
/*     */   private void processActualizarDatos(TicketLiverpool ticketLiverpool, Context context, OperatorSession session) {
/*  91 */     boolean needsConfirmData = context.getBool("confirmUpdateDataCustomer", false);
/*     */     
/*  93 */     String mail = null, customerPhone = null, name = null, fatherSurname = null, motherSurname = null;
/*     */     
/*  95 */     String customerIdClient = null;
/*     */     
/*  97 */     if (context.get("customerCurrentMail") != null) {
/*  98 */       mail = (String)context.get("customerCurrentMail");
/*  99 */       if (StringUtils.isEmpty(mail)) {
/* 100 */         mail = ticketLiverpool.getCustomerCdpResponse().getCorreoElectronico();
/*     */       }
/* 102 */       validaMail(mail, context);
/* 103 */       ticketLiverpool.getCustomerCdpResponse().setCorreoElectronico(mail);
/* 104 */       ticketLiverpool.getCustomerCdpResponse().setMailInvalido(false);
/*     */     }
/* 106 */     else if (ticketLiverpool != null && ticketLiverpool.getCustomerCdpResponse() != null) {
/* 107 */       mail = ticketLiverpool.getCustomerCdpResponse().getCorreoElectronico();
/*     */     } 
/*     */     
/* 110 */     if (context.get("customerCurrentPhone") != null) {
/* 111 */       customerPhone = (String)context.get("customerCurrentPhone");
/* 112 */       if (StringUtils.isEmpty(customerPhone)) {
/* 113 */         customerPhone = ticketLiverpool.getCustomerCdpResponse().getNumerCelular();
/*     */       }
/* 115 */       validaPhone(customerPhone, context);
/* 116 */       ticketLiverpool.getCustomerCdpResponse().setNumerCelular(customerPhone);
/* 117 */     } else if (ticketLiverpool != null && ticketLiverpool.getCustomerCdpResponse() != null) {
/* 118 */       customerPhone = ticketLiverpool.getCustomerCdpResponse().getNumerCelular();
/*     */     } 
/*     */     
/* 121 */     if (context.get("customerName") != null) {
/* 122 */       name = (String)context.get("customerName");
/* 123 */       if (StringUtils.isEmpty(name)) {
/* 124 */         name = ticketLiverpool.getCustomerCdpResponse().getNombre();
/*     */       }
/* 126 */       validaName(name, context);
/* 127 */       ticketLiverpool.getCustomerCdpResponse().setNombre(name);
/* 128 */     } else if (ticketLiverpool != null && ticketLiverpool.getCustomerCdpResponse() != null) {
/* 129 */       name = ticketLiverpool.getCustomerCdpResponse().getNombre();
/*     */     } 
/*     */     
/* 132 */     if (context.get("customerFatherSurname") != null) {
/* 133 */       fatherSurname = (String)context.get("customerFatherSurname");
/* 134 */       if (StringUtils.isEmpty(fatherSurname)) {
/* 135 */         fatherSurname = ticketLiverpool.getCustomerCdpResponse().getApellidoPaterno();
/*     */       }
/* 137 */       validaApellidoPaterno(fatherSurname, context);
/* 138 */       ticketLiverpool.getCustomerCdpResponse().setApellidoPaterno(fatherSurname);
/* 139 */     } else if (ticketLiverpool != null && ticketLiverpool.getCustomerCdpResponse() != null) {
/* 140 */       fatherSurname = ticketLiverpool.getCustomerCdpResponse().getApellidoPaterno();
/*     */     } 
/*     */     
/* 143 */     if (context.get("customerMotherSurname") != null) {
/* 144 */       motherSurname = (String)context.get("customerMotherSurname");
/* 145 */       if (StringUtils.isEmpty(motherSurname)) {
/* 146 */         motherSurname = ticketLiverpool.getCustomerCdpResponse().getApellidoMaterno();
/*     */       }
/* 148 */       validaApellidoMaterno(motherSurname, context);
/* 149 */       ticketLiverpool.getCustomerCdpResponse().setApellidoMaterno(motherSurname);
/* 150 */     } else if (ticketLiverpool != null && ticketLiverpool.getCustomerCdpResponse() != null) {
/* 151 */       motherSurname = ticketLiverpool.getCustomerCdpResponse().getApellidoMaterno();
/*     */     } 
/*     */     
/* 154 */     if (context.get("customerIdClient") != null) {
/* 155 */       customerIdClient = (String)context.get("customerIdClient");
/* 156 */       if (StringUtils.isNotEmpty(customerIdClient)) {
/* 157 */         ticketLiverpool.getCustomerCdpResponse().setIdCliente(customerIdClient);
/*     */       }
/* 159 */     } else if (ticketLiverpool != null && ticketLiverpool.getCustomerCdpResponse() != null && ticketLiverpool
/* 160 */       .getCustomerCdpResponse().getIdCliente() != null) {
/* 161 */       customerIdClient = ticketLiverpool.getCustomerCdpResponse().getIdCliente();
/* 162 */       if (StringUtils.isNotEmpty(customerIdClient)) {
/* 163 */         context.put("customerIdClient", customerIdClient);
/*     */       }
/*     */     }
/* 166 */     else if (ticketLiverpool.getClientesList() != null && !ticketLiverpool.getClientesList().isEmpty()) {
/* 167 */       CustomerCdpResponse customer = ticketLiverpool.getClientesList().get(0);
/* 168 */       if (customer != null && customer.getAccount().equals(ticketLiverpool.getCustomerCdpResponse().getAccount()) && 
/* 169 */         StringUtils.isNotEmpty(customer.getIdCliente())) {
/* 170 */         ticketLiverpool.getCustomerCdpResponse().setIdCliente(customer.getIdCliente());
/*     */       }
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 178 */     if (needsConfirmData) {
/*     */       
/* 180 */       if (name == null || name.trim().equals("") || customerPhone == null || customerPhone.trim().equals("") || fatherSurname == null || fatherSurname
/* 181 */         .trim().equals("") || motherSurname == null || motherSurname
/* 182 */         .trim().equals("") || mail == null || mail
/* 183 */         .trim().equals("")) {
/* 184 */         createBcException("confirmDataCliente", 51214);
/*     */       }
/*     */ 
/*     */       
/* 188 */       session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */     }
/*     */     else {
/*     */       
/* 192 */       String flagField = "";
/* 193 */       String flagFieldTitle = "";
/* 194 */       if (context.get("flagField") == null || "customerEmail"
/* 195 */         .equalsIgnoreCase((String)context.get("flagField")) || "customerNewMail"
/* 196 */         .equalsIgnoreCase((String)context.get("flagField")) || "yCalle"
/* 197 */         .equalsIgnoreCase((String)context.get("flagField")) || "rfc"
/* 198 */         .equalsIgnoreCase((String)context.get("flagField")) || "comentario"
/* 199 */         .equalsIgnoreCase((String)context.get("flagField"))) {
/* 200 */         flagField = "customerCurrentMail";
/* 201 */         flagFieldTitle = "title.customerCurrentMail";
/*     */       } else {
/* 203 */         flagField = context.get("flagField").toString();
/*     */         
/* 205 */         if (flagField.equals("customerCurrentMail")) {
/* 206 */           flagField = "customerCurrentPhone";
/* 207 */           flagFieldTitle = "title.customerCurrentPhone";
/* 208 */         } else if (flagField.equals("customerCurrentPhone") || flagField
/* 209 */           .equals("omnicanalCustomerTelephone") || flagField
/* 210 */           .equals("account")) {
/* 211 */           flagField = "customerName";
/* 212 */           flagFieldTitle = "labelTitleName";
/* 213 */         } else if (flagField.equals("customerName")) {
/* 214 */           flagField = "customerFatherSurname";
/* 215 */           flagFieldTitle = "labelTitleFatherSurname";
/* 216 */         } else if (flagField.equals("customerFatherSurname")) {
/* 217 */           flagField = "customerMotherSurname";
/* 218 */           flagFieldTitle = "labelTitleMotherSurname";
/* 219 */         } else if (flagField.equals("customerMotherSurname")) {
/* 220 */           flagField = "customerCurrentMail";
/* 221 */           flagFieldTitle = "title.customerCurrentMail";
/*     */         } 
/*     */       } 
/* 224 */       createFieldsRequestCustomerRegistration(session, flagField, flagFieldTitle, mail, customerPhone, name, fatherSurname, motherSurname);
/*     */     } 
/* 226 */     context.put("actualizarDatos", Boolean.TRUE);
/*     */     
/* 228 */     session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/* 229 */     context.put("transaction", ticketLiverpool);
/*     */   }
/*     */   
/*     */   private void validaApellidoMaterno(String motherSurname, Context context) {
/* 233 */     motherSurname = (motherSurname != null) ? motherSurname.trim() : "";
/* 234 */     if (!Util.validateNameLenght(motherSurname)) {
/* 235 */       createBcException("customerMotherSurname", 11320);
/*     */     }
/*     */ 
/*     */     
/* 239 */     if (motherSurname.trim().equals("") || Util.validateSpaceNumeric(motherSurname)) {
/* 240 */       createBcException("customerMotherSurname", 11488);
/*     */     }
/*     */     
/* 243 */     context.put("customerMotherSurname", motherSurname);
/*     */   }
/*     */   
/*     */   private void validaApellidoPaterno(String fatherSurname, Context context) {
/* 247 */     fatherSurname = (fatherSurname != null) ? fatherSurname.trim() : "";
/* 248 */     if (!Util.validateNameLenght(fatherSurname)) {
/* 249 */       createBcException("customerFatherSurname", 11320);
/*     */     }
/*     */ 
/*     */     
/* 253 */     if (fatherSurname.trim().equals("") || Util.validateSpaceNumeric(fatherSurname)) {
/* 254 */       createBcException("customerFatherSurname", 11487);
/*     */     }
/*     */ 
/*     */     
/* 258 */     context.put("customerFatherSurname", fatherSurname);
/*     */   }
/*     */   
/*     */   private void validaName(String name, Context context) {
/* 262 */     name = (name != null) ? name.trim() : "";
/* 263 */     if (!Util.validateNameLenght(name)) {
/* 264 */       createBcException("customerName", 11320);
/*     */     }
/*     */     
/* 267 */     if (name.trim().equals("") || Util.validateSpaceNumeric(name)) {
/* 268 */       createBcException("customerName", 11481);
/*     */     }
/* 270 */     context.put("customerName", name);
/*     */   }
/*     */ 
/*     */   
/*     */   private void validaPhone(String customerPhone, Context context) {
/* 275 */     customerPhone = (customerPhone != null) ? customerPhone.trim() : "";
/* 276 */     if (StringUtils.isEmpty(customerPhone) || !StringUtils.isNumeric(customerPhone)) {
/* 277 */       createBcException("customerCurrentPhone", 11489);
/*     */     }
/*     */ 
/*     */     
/* 281 */     if (customerPhone.length() != 10) {
/* 282 */       createBcException("customerCurrentPhone", 11486);
/*     */     }
/*     */ 
/*     */     
/* 286 */     context.put("customerCurrentPhone", customerPhone);
/*     */   }
/*     */   
/*     */   private void validaMail(String mail, Context context) {
/* 290 */     logger.debug("mail: " + mail);
/*     */ 
/*     */     
/* 293 */     mail = (mail != null) ? mail.trim() : "";
/* 294 */     if ("".equals(mail)) {
/* 295 */       createBcException("customerCurrentMail", 11479);
/*     */     }
/*     */     
/* 298 */     if (mail.length() > 30) {
/* 299 */       createBcException("customerCurrentMail", 11320);
/*     */     }
/*     */ 
/*     */     
/* 303 */     if (!Util.validateMailIncluyente(mail)) {
/* 304 */       createBcException("customerCurrentMail", 11479);
/*     */     }
/*     */ 
/*     */     
/* 308 */     context.put("customerCurrentMail", mail);
/*     */   }
/*     */   
/*     */   private void createBcException(String field, int exceptionKey) {
/* 312 */     BcException e = BcBusinessExceptionFactory.create(exceptionKey);
/* 313 */     e.setContextString(field);
/* 314 */     throw e;
/*     */   }
/*     */   
/*     */   private void createFieldsRequestCustomerRegistration(OperatorSession session, String field, String tittle, String mail, String customerPhone, String name, String fatherSurname, String motherSurname) {
/* 318 */     FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest(field, "alphanumeric", field, tittle);
/*     */     
/* 320 */     List additionalFields = new ArrayList();
/* 321 */     FieldLiverpoolRequest additionalFieldRequest = new FieldLiverpoolRequest("customerCurrentMail", "alphanumeric", mail);
/*     */     
/* 323 */     additionalFields.add(additionalFieldRequest);
/* 324 */     additionalFieldRequest = new FieldLiverpoolRequest("customerCurrentPhone", "alphanumeric", customerPhone);
/*     */     
/* 326 */     additionalFields.add(additionalFieldRequest);
/* 327 */     additionalFieldRequest = new FieldLiverpoolRequest("customerName", "alphanumeric", name);
/*     */     
/* 329 */     additionalFields.add(additionalFieldRequest);
/* 330 */     additionalFieldRequest = new FieldLiverpoolRequest("customerFatherSurname", "alphanumeric", fatherSurname);
/*     */     
/* 332 */     additionalFields.add(additionalFieldRequest);
/* 333 */     additionalFieldRequest = new FieldLiverpoolRequest("customerMotherSurname", "alphanumeric", motherSurname);
/*     */     
/* 335 */     additionalFields.add(additionalFieldRequest);
/* 336 */     fieldRequest.putAdditionalInformation("subTitleAdditional", 
/* 337 */         Messages.get("label.required.actualizarDatos"));
/* 338 */     fieldRequest.putAdditionalInformation("additionalFields", additionalFields);
/* 339 */     fieldRequest.putAdditionalInformation("multiType", "updateCustomer");
/*     */ 
/*     */ 
/*     */     
/* 343 */     session.addFieldRequest((FieldRequest)fieldRequest);
/* 344 */     throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\UpdateCustomerCdpRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */