/*
 * Claude Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package app.krista.extensions.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.DiscussionHandler;
import app.krista.extensions.dto.DocumentSet;
import app.krista.extensions.util.ExtensionUtils;
import app.krista.extensions.util.KristaMediaClientUtil;
import app.krista.model.base.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static app.krista.extensions.util.CatalogRequestLogger.*;

import javax.inject.Inject;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Domain(id = "catEntryDomain_6568c455-2416-4fcf-8d7a-2f3e0bef059b",
        name = "LLMs",
        ecosystemId = "catEntryEcosystem_d3b05047-07b0-4b06-95a3-9fb8f7f608d9",
        ecosystemName = "Krista",
        ecosystemVersion = "f516667a-191f-4df9-b492-777976d293d4")
public class DiscussionArea {

    private static final Logger LOGGER = LoggerFactory.getLogger(DiscussionArea.class);
    private final KristaMediaClientUtil mediaClientUtil;

    @Inject
    public DiscussionArea(KristaMediaClientUtil mediaClientUtil) {
        this.mediaClientUtil = mediaClientUtil;
    }

    @CatalogRequest(
            id = "localDomainRequest_91d59bfc-57bf-4d92-b455-41d767573c16",
            name = "Add Documents to Discussion",
            description = "This request takes list of files and session id of discussion. Then add these list of files to the corresponding discussion",
            area = "Discussion",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field.Boolean(name = "Successful", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse addDocumentsToDiscussion(
            @Field.File(name = "Files", multipleFileUpload = true, required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) List<File> files,
            @Field.Text(name = "Session Id", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String sessionId) {

        logOperationStart("Add Documents to Discussion");
        logRequestParams("sessionId", sessionId, "fileCount", files != null ? files.size() : 0);

        try {
            List<DocumentSet> documents = new ArrayList<>();
            for (File file : files) {
                java.io.File javaFile = mediaClientUtil.downloadFileHandler(file);
                documents.add(new DocumentSet(javaFile, readFileAsBytes(javaFile)));
            }
            boolean successful = DiscussionHandler.addDocuments(sessionId, documents);

            logSuccess("'Add Documents to Discussion' operation completed successfully - sessionId={}, successful={}",
                sessionId, successful);

            return new ExtensionResponse(ExtensionResponse.Result.SUCCESS, Map.of("Successful", successful), null, null, null);

        } catch (Exception cause) {
            logOperationFailure("Add Documents to Discussion", cause,
                "sessionId", sessionId, "fileCount", files != null ? files.size() : 0);
            return ExtensionUtils.handleExceptionResponse(LOGGER, "Add Documents to Discussion", cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_479416d1-1490-42a7-bbe4-5db5a0db4b55",
            name = "Create Discussion",
            description = "This request creates new discussion session and returns the session id of newly created discussion",
            area = "Discussion",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field.Text(name = "Session Id", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse createDiscussion() {
        logOperationStart("Create Discussion");

        String sessionId = DiscussionHandler.createDocumentSet();

        logSuccess("'Create Discussion' operation completed successfully - sessionId={}", sessionId);

        return new ExtensionResponse(ExtensionResponse.Result.SUCCESS, Map.of("Session Id", sessionId), null, null, null);
    }

    @CatalogRequest(
            id = "localDomainRequest_b19cd754-d4ca-42f3-8a9e-419ef8d8068c",
            name = "Delete Discussion",
            description = "This request takes session id of the discussion and then deletes corresponding discussion along with whatever data files are present in that discussion",
            area = "Discussion",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field.Boolean(name = "Successful", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse deleteDiscussion(
            @Field.Text(name = "Session Id", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String sessionId) {

        logOperationStart("Delete Discussion");
        logRequestParams("sessionId", sessionId);

        try {
            boolean successful = DiscussionHandler.deleteDocumentSet(sessionId);

            logSuccess("'Delete Discussion' operation completed successfully - sessionId={}, successful={}",
                sessionId, successful);

            return new ExtensionResponse(ExtensionResponse.Result.SUCCESS, Map.of("Successful", successful), null, null, null);

        } catch (Exception cause) {
            logOperationFailure("Delete Discussion", cause, "sessionId", sessionId);
            return ExtensionUtils.handleExceptionResponse(LOGGER, "Delete Discussion", cause);
        }
    }

    /**
     * Reads a file and returns its contents as a byte array.
     * Uses try-with-resources to ensure proper file stream closure.
     *
     * @param file the file to read
     * @return the file contents as a byte array
     * @throws IOException if the file cannot be read or accessed
     */
    private static byte[] readFileAsBytes(java.io.File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] fileBytes = new byte[(int) file.length()];
            fis.read(fileBytes);
            return fileBytes;
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_79be0602-0774-46c3-b404-bd1002190947",
            name = "Add instructions to the Discussion",
            description = "This request takes instructions and session id of discussion. Then add these instructions to the corresponding discussion",
            area = "Discussion",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field.Boolean(name = "Success", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse addInstructionsToTheDiscussion(
            @Field.Text(name = "Session Id", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String sessionId,
            @Field(name = "Instructions", type = "Paragraph", required = true, attributes = {@Attribute(name = "visualWidth", value = "L")}, options = {}) String instructions) {

        logOperationStart("Add instructions to the Discussion");
        logRequestParams("sessionId", sessionId, "instructionsLength", safeLength(instructions));

        try {
            boolean successful = DiscussionHandler.addInstruction(sessionId, instructions);

            logSuccess("'Add instructions to the Discussion' operation completed successfully - sessionId={}, successful={}",
                sessionId, successful);

            return new ExtensionResponse(ExtensionResponse.Result.SUCCESS, Map.of("Success", successful), null, null, null);

        } catch (Exception cause) {
            logOperationFailure("Add instructions to the Discussion", cause,
                "sessionId", sessionId, "instructionsLength", safeLength(instructions));
            return ExtensionUtils.handleExceptionResponse(LOGGER, "Add instructions to the Discussion", cause);
        }
    }
    @CatalogRequest(
            id = "localDomainRequest_2a0d0a5d-fd1a-4597-92c1-972030db3c14",
            name = "Add QnA to a Discussion",
            description = "You can add Q/A of different model to provide context in Claude Discussion.",
            area = "Discussion",
            type = CatalogRequest.Type.CHANGE_SYSTEM)
    @Field.Boolean(name = "Success", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse addQnAToADiscussion(
            @Field.Text(name = "Discussion Id", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String discussionId,
            @Field.Text(name = "Unique Name", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String uniqueName,
            @Field.Text(name = "Question", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String question,
            @Field(name = "Answer", type = "Paragraph", required = false, attributes = {@Attribute(name = "visualWidth", value = "L")}, options = {}) String answer) {

        logOperationStart("Add QnA to a Discussion");
        logRequestParams("discussionId", discussionId, "questionLength", safeLength(question), "answerLength", safeLength(answer));

        try {
            // Add user message with the question
            DiscussionHandler.addMessage(discussionId, "user", question);

            // Add assistant message with the answer
            DiscussionHandler.addMessage(discussionId, "assistant", answer);

            logSuccess("'Add QnA to a Discussion' operation completed successfully - discussionId={}", discussionId);

            // Return success response
            return new ExtensionResponse(ExtensionResponse.Result.SUCCESS, Map.of("Success", true), null, null, null);

        } catch (Exception cause) {
            logOperationFailure("Add QnA to a Discussion", cause,
                "discussionId", discussionId, "questionLength", safeLength(question), "answerLength", safeLength(answer));
            return ExtensionUtils.handleExceptionResponse(LOGGER, "Add QnA to a Discussion", cause);
        }
    }
}
