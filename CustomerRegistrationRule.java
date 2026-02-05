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
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.ExceptionUtils;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.CustomerCdpResponse;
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
/*     */ public class CustomerRegistrationRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  29 */   private static final Logger logger = Logger.getLogger(CustomerRegistrationRule.class);
/*     */   
/*     */   private static final String prefixTittle = "title.";
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  35 */     boolean needsConfirmData = context.getBool("confirmDataSearchCustomer", false);
/*     */     
/*  37 */     String currentMail = (String)context.get("customerCurrentMail");
/*  38 */     String currentPhone = (String)context.get("customerCurrentPhone");
/*     */     
/*  40 */     OperatorSession session = (OperatorSession)context.get("session");
/*  41 */     Transaction transaction = session.getSerializedTransaction().getTransaction();
/*  42 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)transaction;
/*     */     
/*  44 */     CustomerCdpResponse customerCdpResponse = ticketLiverpool.getCustomerCdpResponse();
/*     */     
/*  46 */     if (customerCdpResponse != null) {
/*  47 */       logger.debug("customerCdpResponse: " + customerCdpResponse.toString());
/*  48 */       logger.debug("tarjetas map2: " + ticketLiverpool.getTarjetasMap());
/*     */     } 
/*     */     
/*  51 */     if (ticketLiverpool.isGravty() && ticketLiverpool.hasGravityCustomer()) {
/*  52 */       return null;
/*     */     }
/*     */ 
/*     */     
/*  56 */     if (currentMail != null) {
/*  57 */       if (StringUtils.isEmpty(currentMail) && (
/*  58 */         ticketLiverpool.getCustomerCdpResponse() == null || 
/*  59 */         StringUtils.isEmpty(ticketLiverpool.getCustomerCdpResponse().getCorreoElectronico()))) {
/*  60 */         ExceptionUtils.createBcException("customerCurrentMail", 11479, currentMail);
/*     */       }
/*     */ 
/*     */ 
/*     */       
/*  65 */       if (StringUtils.isNotEmpty(currentMail) && !Util.validateMailIncluyente(currentMail)) {
/*  66 */         ExceptionUtils.createBcException("customerCurrentMail", 11479, currentMail);
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/*  71 */     if (currentPhone != null) {
/*     */       
/*  73 */       if (StringUtils.isEmpty(currentPhone) && (
/*  74 */         ticketLiverpool.getCustomerCdpResponse() == null || 
/*  75 */         StringUtils.isEmpty(ticketLiverpool.getCustomerCdpResponse().getNumerCelular()))) {
/*  76 */         createBcException("customerCurrentPhone", 11489);
/*     */       }
/*     */ 
/*     */ 
/*     */       
/*  81 */       if (StringUtils.isNotEmpty(currentPhone) && !StringUtils.isNumeric(currentPhone)) {
/*  82 */         createBcException("customerCurrentPhone", 11489);
/*     */       }
/*     */       
/*  85 */       if (StringUtils.isNotEmpty(currentPhone) && (currentPhone.length() > 10 || currentPhone.length() < 10)) {
/*  86 */         createBcException("customerCurrentPhone", 11486);
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/*  91 */     String name = (String)context.get("customerName");
/*     */     
/*  93 */     if (name != null) {
/*     */ 
/*     */ 
/*     */       
/*  97 */       name = name.trim();
/*     */ 
/*     */       
/* 100 */       if (StringUtils.isNotEmpty(name) && Util.hasInvalidCharacters(name)) {
/* 101 */         createBcException("customerName", 11481);
/*     */       }
/*     */ 
/*     */       
/* 105 */       if (StringUtils.isEmpty(name) && (
/* 106 */         ticketLiverpool.getCustomerCdpResponse() == null || 
/* 107 */         StringUtils.isEmpty(ticketLiverpool.getCustomerCdpResponse().getNombre()))) {
/* 108 */         createBcException("customerName", 11481);
/*     */       }
/*     */ 
/*     */ 
/*     */       
/* 113 */       if (StringUtils.isNotEmpty(name) && !Util.validateNameLenght(name)) {
/* 114 */         createBcException("customerName", 11320);
/*     */       }
/*     */ 
/*     */       
/* 118 */       if (ticketLiverpool.getCustomerCdpResponse() != null) {
/*     */         
/* 120 */         if (StringUtils.isNotEmpty(name))
/* 121 */           ticketLiverpool.getCustomerCdpResponse().setNombre(name); 
/* 122 */         session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */       } else {
/* 124 */         customerCdpResponse = new CustomerCdpResponse();
/*     */         
/* 126 */         customerCdpResponse.setNombre(name);
/* 127 */         ticketLiverpool.setCustomerCdpResponse(customerCdpResponse);
/* 128 */         session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 133 */     String fatherSurname = (String)context.get("customerFatherSurname");
/*     */     
/* 135 */     if (fatherSurname != null) {
/* 136 */       fatherSurname = fatherSurname.trim();
/*     */ 
/*     */       
/* 139 */       if (StringUtils.isNotEmpty(fatherSurname) && Util.hasInvalidCharacters(fatherSurname)) {
/* 140 */         createBcException("customerFatherSurname", 11487);
/*     */       }
/*     */ 
/*     */       
/* 144 */       if (StringUtils.isEmpty(fatherSurname) && (
/* 145 */         ticketLiverpool.getCustomerCdpResponse() == null || 
/* 146 */         StringUtils.isEmpty(ticketLiverpool.getCustomerCdpResponse().getApellidoPaterno()))) {
/* 147 */         createBcException("customerFatherSurname", 11487);
/*     */       }
/*     */ 
/*     */ 
/*     */       
/* 152 */       if (StringUtils.isNotEmpty(fatherSurname) && !Util.validateNameLenght(fatherSurname)) {
/* 153 */         createBcException("customerFatherSurname", 11320);
/*     */       }
/*     */ 
/*     */       
/* 157 */       if (ticketLiverpool.getCustomerCdpResponse() != null) {
/*     */         
/* 159 */         if (StringUtils.isNotEmpty(fatherSurname))
/* 160 */           ticketLiverpool.getCustomerCdpResponse().setApellidoPaterno(fatherSurname); 
/* 161 */         session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */       } else {
/* 163 */         customerCdpResponse = new CustomerCdpResponse();
/* 164 */         customerCdpResponse.setApellidoPaterno(fatherSurname);
/* 165 */         ticketLiverpool.setCustomerCdpResponse(customerCdpResponse);
/* 166 */         session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 171 */     String motherSurname = (String)context.get("customerMotherSurname");
/*     */     
/* 173 */     if (motherSurname != null) {
/* 174 */       motherSurname = motherSurname.trim();
/*     */ 
/*     */       
/* 177 */       if (StringUtils.isNotEmpty(motherSurname) && Util.hasInvalidCharacters(motherSurname)) {
/* 178 */         createBcException("customerMotherSurname", 11488);
/*     */       }
/*     */ 
/*     */       
/* 182 */       if (StringUtils.isEmpty(motherSurname) && (
/* 183 */         ticketLiverpool.getCustomerCdpResponse() == null || 
/* 184 */         StringUtils.isEmpty(ticketLiverpool.getCustomerCdpResponse().getApellidoMaterno()))) {
/* 185 */         createBcException("customerMotherSurname", 11488);
/*     */       }
/*     */ 
/*     */ 
/*     */       
/* 190 */       if (StringUtils.isNotEmpty(motherSurname) && !Util.validateNameLenght(motherSurname)) {
/* 191 */         createBcException("customerMotherSurname", 11320);
/*     */       }
/*     */ 
/*     */       
/* 195 */       if (ticketLiverpool.getCustomerCdpResponse() != null) {
/*     */         
/* 197 */         if (StringUtils.isNotEmpty(motherSurname))
/* 198 */           ticketLiverpool.getCustomerCdpResponse().setApellidoMaterno(motherSurname); 
/* 199 */         session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */       } else {
/* 201 */         customerCdpResponse = new CustomerCdpResponse();
/* 202 */         customerCdpResponse.setApellidoMaterno(motherSurname);
/* 203 */         ticketLiverpool.setCustomerCdpResponse(customerCdpResponse);
/* 204 */         session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */       } 
/*     */     } 
/*     */     
/* 208 */     String title = "";
/*     */ 
/*     */     
/* 211 */     if (ticketLiverpool.getCustomerCdpResponse() != null) {
/* 212 */       customerCdpResponse = ticketLiverpool.getCustomerCdpResponse();
/*     */       
/* 214 */       if (StringUtils.isNotEmpty(customerCdpResponse.getCorreoElectronico())) {
/* 215 */         if (StringUtils.isNotEmpty(currentMail)) {
/* 216 */           ticketLiverpool.getCustomerCdpResponse().setCorreoElectronico(currentMail);
/*     */         } else {
/* 218 */           currentMail = customerCdpResponse.getCorreoElectronico();
/* 219 */           context.put("customerCurrentMail", currentMail);
/*     */         } 
/*     */       }
/* 222 */       if (StringUtils.isNotEmpty(customerCdpResponse.getNumerCelular())) {
/* 223 */         if (StringUtils.isNotEmpty(currentPhone)) {
/* 224 */           ticketLiverpool.getCustomerCdpResponse().setNumerCelular(currentPhone);
/*     */         } else {
/* 226 */           currentPhone = customerCdpResponse.getNumerCelular();
/* 227 */           context.put("customerCurrentPhone", currentPhone);
/*     */         } 
/*     */       }
/* 230 */       if (StringUtils.isNotEmpty(customerCdpResponse.getNombre())) {
/* 231 */         if (StringUtils.isNotEmpty(name)) {
/* 232 */           ticketLiverpool.getCustomerCdpResponse().setNombre(name);
/*     */         } else {
/* 234 */           name = customerCdpResponse.getNombre();
/* 235 */           context.put("customerName", name);
/*     */         } 
/*     */       }
/* 238 */       if (StringUtils.isNotEmpty(customerCdpResponse.getApellidoPaterno())) {
/* 239 */         if (StringUtils.isNotEmpty(fatherSurname)) {
/* 240 */           ticketLiverpool.getCustomerCdpResponse().setApellidoPaterno(fatherSurname);
/*     */         } else {
/* 242 */           fatherSurname = customerCdpResponse.getApellidoPaterno();
/* 243 */           context.put("customerFatherSurname", fatherSurname);
/*     */         } 
/*     */       }
/* 246 */       if (StringUtils.isNotEmpty(customerCdpResponse.getApellidoMaterno())) {
/* 247 */         if (StringUtils.isNotEmpty(motherSurname)) {
/* 248 */           ticketLiverpool.getCustomerCdpResponse().setApellidoMaterno(motherSurname);
/*     */         } else {
/* 250 */           motherSurname = customerCdpResponse.getApellidoMaterno();
/* 251 */           context.put("customerMotherSurname", motherSurname);
/*     */         } 
/*     */       }
/*     */     } 
/*     */     
/* 256 */     title = Messages.get("label.required.altaCliente");
/*     */ 
/*     */     
/* 259 */     CustomerCdpResponse customerCdp = ticketLiverpool.getCustomerCdpResponse();
/*     */     
/* 261 */     if (customerCdp != null && !customerCdp.isNewCustomer())
/*     */     {
/* 263 */       title = Messages.get("label.required.altaCliente");
/*     */     }
/* 265 */     String cdpCustomerEmail = (String)context.get("cdpCustomerEmail");
/* 266 */     if (title.equals(Messages.get("label.required.altaCliente")) && 
/* 267 */       StringUtils.isNotEmpty(cdpCustomerEmail)) {
/* 268 */       context.put("customerEmail", cdpCustomerEmail);
/*     */     }
/*     */     
/* 271 */     String customerMail = (String)context.get("customerEmail");
/* 272 */     String customerPhone = (String)context.get("customerPhone");
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 277 */     if (currentMail == null) {
/*     */       
/* 279 */       if (StringUtils.isNotEmpty(customerMail)) {
/* 280 */         currentMail = customerMail;
/* 281 */         if (ticketLiverpool.getCustomerCdpResponse() != null) {
/* 282 */           ticketLiverpool.getCustomerCdpResponse().setCorreoElectronico(currentMail);
/*     */         } else {
/* 284 */           customerCdpResponse = new CustomerCdpResponse();
/* 285 */           customerCdpResponse.setCorreoElectronico(currentMail);
/* 286 */           ticketLiverpool.setCustomerCdpResponse(customerCdpResponse);
/* 287 */           session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */         } 
/*     */       } else {
/*     */         
/* 291 */         if (currentPhone == null && StringUtils.isNotEmpty(customerPhone)) {
/* 292 */           currentPhone = customerPhone;
/*     */         }
/* 294 */         createFieldsRequestCustomerRegistration(session, "customerCurrentMail", "title.customerCurrentMail", currentMail, currentPhone, name, fatherSurname, motherSurname, title);
/*     */       
/*     */       }
/*     */ 
/*     */     
/*     */     }
/* 300 */     else if (StringUtils.isNotEmpty(currentMail)) {
/* 301 */       if (ticketLiverpool.getCustomerCdpResponse() != null) {
/* 302 */         ticketLiverpool.getCustomerCdpResponse().setCorreoElectronico(currentMail);
/* 303 */         session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */       } else {
/* 305 */         customerCdpResponse = new CustomerCdpResponse();
/* 306 */         customerCdpResponse.setCorreoElectronico(currentMail);
/* 307 */         customerCdpResponse.setNewCustomer(true);
/* 308 */         ticketLiverpool.setCustomerCdpResponse(customerCdpResponse);
/* 309 */         session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 314 */     if (currentPhone == null) {
/*     */       
/* 316 */       if (StringUtils.isNotEmpty(customerPhone)) {
/* 317 */         currentPhone = customerPhone;
/* 318 */         if (ticketLiverpool.getCustomerCdpResponse() != null) {
/* 319 */           ticketLiverpool.getCustomerCdpResponse().setNumerCelular(currentPhone);
/* 320 */           session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */         } else {
/* 322 */           customerCdpResponse = new CustomerCdpResponse();
/* 323 */           customerCdpResponse.setNumerCelular(currentPhone);
/* 324 */           customerCdpResponse.setNewCustomer(true);
/* 325 */           ticketLiverpool.setCustomerCdpResponse(customerCdpResponse);
/* 326 */           session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */         } 
/*     */       } else {
/* 329 */         createFieldsRequestCustomerRegistration(session, "customerCurrentPhone", "title.customerCurrentPhone", currentMail, currentPhone, name, fatherSurname, motherSurname, title);
/*     */       
/*     */       }
/*     */ 
/*     */     
/*     */     }
/* 335 */     else if (StringUtils.isNotEmpty(currentPhone)) {
/* 336 */       if (ticketLiverpool.getCustomerCdpResponse() != null) {
/* 337 */         ticketLiverpool.getCustomerCdpResponse().setNumerCelular(currentPhone);
/*     */       } else {
/* 339 */         customerCdpResponse = new CustomerCdpResponse();
/* 340 */         customerCdpResponse.setNumerCelular(currentPhone);
/* 341 */         customerCdpResponse.setNewCustomer(true);
/* 342 */         ticketLiverpool.setCustomerCdpResponse(customerCdpResponse);
/* 343 */         session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 350 */     if (name == null) {
/* 351 */       createFieldsRequestCustomerRegistration(session, "customerName", "labelTitleName", currentMail, currentPhone, name, fatherSurname, motherSurname, title);
/*     */     }
/*     */ 
/*     */     
/* 355 */     if (fatherSurname == null) {
/* 356 */       createFieldsRequestCustomerRegistration(session, "customerFatherSurname", "labelTitleFatherSurname", currentMail, currentPhone, name, fatherSurname, motherSurname, title);
/*     */     }
/*     */ 
/*     */     
/* 360 */     if (motherSurname == null) {
/* 361 */       createFieldsRequestCustomerRegistration(session, "customerMotherSurname", "labelTitleMotherSurname", currentMail, currentPhone, name, fatherSurname, motherSurname, title);
/*     */     }
/*     */ 
/*     */ 
/*     */     
/* 366 */     if (needsConfirmData) {
/*     */       
/* 368 */       if (StringUtils.isEmpty(name) || StringUtils.isEmpty(currentPhone) || 
/* 369 */         StringUtils.isEmpty(fatherSurname) || StringUtils.isEmpty(motherSurname) || 
/* 370 */         StringUtils.isEmpty(currentMail)) {
/* 371 */         createBcException("confirmDataCliente", 51214);
/*     */       }
/*     */ 
/*     */       
/* 375 */       session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */     }
/*     */     else {
/*     */       
/* 379 */       String flagField = "";
/* 380 */       String flagFieldTitle = "";
/* 381 */       if (context.get("flagField") == null || context
/* 382 */         .get("flagField").equals("customerEmail") || context
/* 383 */         .get("flagField").equals("account")) {
/* 384 */         flagField = "customerCurrentMail";
/* 385 */         flagFieldTitle = "title.customerCurrentMail";
/*     */         
/* 387 */         if (context.get("flagField") == null && currentPhone != null) {
/*     */ 
/*     */ 
/*     */ 
/*     */           
/* 392 */           boolean isInvalidCustomerTelephone = (ticketLiverpool.getCustomerCdpResponse() != null && context.getBoolean("isInvalidCustomerTelephone", Boolean.FALSE).booleanValue());
/*     */ 
/*     */           
/* 395 */           if (isInvalidCustomerTelephone) {
/* 396 */             flagField = "customerCurrentPhone";
/* 397 */             flagFieldTitle = "title.customerCurrentPhone";
/*     */           } 
/*     */         } 
/*     */       } else {
/* 401 */         flagField = context.get("flagField").toString();
/*     */         
/* 403 */         if (flagField.equals("customerCurrentMail")) {
/* 404 */           flagField = "customerCurrentPhone";
/* 405 */           flagFieldTitle = "title.customerCurrentPhone";
/* 406 */         } else if (flagField.equals("customerCurrentPhone") || flagField
/* 407 */           .equals("omnicanalCustomerTelephone")) {
/* 408 */           flagField = "customerName";
/* 409 */           flagFieldTitle = "labelTitleName";
/* 410 */         } else if (flagField.equals("customerName")) {
/* 411 */           flagField = "customerFatherSurname";
/* 412 */           flagFieldTitle = "labelTitleFatherSurname";
/* 413 */         } else if (flagField.equals("customerFatherSurname")) {
/* 414 */           flagField = "customerMotherSurname";
/* 415 */           flagFieldTitle = "labelTitleMotherSurname";
/* 416 */         } else if (flagField.equals("customerMotherSurname")) {
/* 417 */           flagField = "customerCurrentMail";
/* 418 */           flagFieldTitle = "title.customerCurrentMail";
/*     */         } else {
/* 420 */           flagField = "customerCurrentMail";
/* 421 */           flagFieldTitle = "title.customerCurrentMail";
/*     */         } 
/*     */       } 
/*     */       
/* 425 */       createFieldsRequestCustomerRegistration(session, flagField, flagFieldTitle, currentMail, currentPhone, name, fatherSurname, motherSurname, title);
/*     */     } 
/* 427 */     logger.debug("Encendemos bandera de alta cliente. altaCliente=true");
/* 428 */     context.put("altaCliente", Boolean.TRUE);
/*     */     
/* 430 */     logger.debug("Valor de ticketDigital.isNewCustomer: " + ticketLiverpool.isNewCustomer());
/*     */     
/* 432 */     return null;
/*     */   }
/*     */   
/*     */   private void createBcException(String field, int exceptionKey) {
/* 436 */     BcException e = BcBusinessExceptionFactory.create(exceptionKey);
/* 437 */     e.setContextString(field);
/* 438 */     throw e;
/*     */   }
/*     */   
/*     */   private void createFieldsRequestCustomerRegistration(OperatorSession session, String field, String tittle, String mail, String customerPhone, String name, String fatherSurname, String motherSurname, String title) {
/* 442 */     FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest(field, "alphanumeric", field, tittle);
/*     */     
/* 444 */     List additionalFields = new ArrayList();
/* 445 */     FieldLiverpoolRequest additionalFieldRequest = new FieldLiverpoolRequest("customerCurrentMail", "alphanumeric", mail);
/*     */     
/* 447 */     additionalFields.add(additionalFieldRequest);
/* 448 */     additionalFieldRequest = new FieldLiverpoolRequest("customerCurrentPhone", "alphanumeric", customerPhone);
/*     */     
/* 450 */     additionalFields.add(additionalFieldRequest);
/* 451 */     additionalFieldRequest = new FieldLiverpoolRequest("customerName", "alphanumeric", name);
/*     */     
/* 453 */     additionalFields.add(additionalFieldRequest);
/* 454 */     additionalFieldRequest = new FieldLiverpoolRequest("customerFatherSurname", "alphanumeric", fatherSurname);
/*     */     
/* 456 */     additionalFields.add(additionalFieldRequest);
/* 457 */     additionalFieldRequest = new FieldLiverpoolRequest("customerMotherSurname", "alphanumeric", motherSurname);
/*     */     
/* 459 */     additionalFields.add(additionalFieldRequest);
/* 460 */     fieldRequest.putAdditionalInformation("subTitleAdditional", title);
/*     */     
/* 462 */     fieldRequest.putAdditionalInformation("additionalFields", additionalFields);
/* 463 */     fieldRequest.putAdditionalInformation("multiType", "addCustomer");
/*     */ 
/*     */     
/* 466 */     session.addFieldRequest((FieldRequest)fieldRequest);
/* 467 */     throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\CustomerRegistrationRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */