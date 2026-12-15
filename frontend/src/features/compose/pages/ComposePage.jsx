import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { Send, Clock, Save, LoaderCircle } from 'lucide-react'

import api from '../../../services/api/apiClient'

const composeSchema = z.object({
  senderId: z.string().min(1, 'Select a sender'),
  recipient: z.string().email('Enter a valid email address'),
  subject: z.string().min(1, 'Subject is required').max(998),
  body: z.string().min(1, 'Email body cannot be empty'),
})

function getErrorMessage(error) {
  return error.response?.data?.detail
    || error.response?.data?.message
    || error.message
    || 'Something went wrong'
}

export default function ComposePage() {
  const queryClient = useQueryClient()

  const [scheduledAt, setScheduledAt] = useState('')
  const [feedback, setFeedback] = useState(null)

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({
    resolver: zodResolver(composeSchema),
    defaultValues: {
      senderId: '',
      recipient: '',
      subject: '',
      body: '',
    },
  })

  // Load connected sender accounts.
  const senderQuery = useQuery({
    queryKey: ['senders'],
    queryFn: async () => {
      const response = await api.get('/senders')
      return response.data
    },
  })

  // Save draft.
  const draftMutation = useMutation({
    mutationFn: async (values) => {
      const response = await api.post('/emails', values)
      return response.data
    },

    onSuccess: () => {
      setFeedback({
        type: 'success',
        message: 'Draft saved successfully.',
      })

      queryClient.invalidateQueries({ queryKey: ['emails'] })
    },

    onError: (error) => {
      setFeedback({
        type: 'error',
        message: getErrorMessage(error),
      })
    },
  })

  // Create draft, then schedule it.
  const scheduleMutation = useMutation({
    mutationFn: async ({ values, scheduledAt: time }) => {
      const draftResponse = await api.post('/emails', values)

      const scheduleResponse = await api.post(
        `/emails/${draftResponse.data.id}/schedule`,
        { scheduledAt: time },
      )

      return scheduleResponse.data
    },

    onSuccess: () => {
      setFeedback({
        type: 'success',
        message: 'Email scheduled successfully!',
      })

      queryClient.invalidateQueries({ queryKey: ['emails'] })
    },

    onError: (error) => {
      setFeedback({
        type: 'error',
        message: `Scheduling failed: ${getErrorMessage(error)}. If the draft was created, it remains saved.`,
      })
    },
  })

  const saveDraft = handleSubmit((values) => {
    setFeedback(null)
    draftMutation.mutate(values)
  })

  const scheduleEmail = handleSubmit((values) => {
    setFeedback(null)

    const date = new Date(scheduledAt)

    if (!scheduledAt || Number.isNaN(date.getTime()) || date <= new Date()) {
      setFeedback({
        type: 'error',
        message: 'Choose a valid future date and time.',
      })
      return
    }

    scheduleMutation.mutate({
      values,
      scheduledAt: date.toISOString(),
    })
  })

  const isPending = draftMutation.isPending || scheduleMutation.isPending

  return (
    <div className="compose-page">
      <div className="page-heading">
        <div>
          <h1>Compose email</h1>
          <p>Create a new email or schedule it for later.</p>
        </div>
      </div>

      <div className="compose-card">
        {senderQuery.isLoading && <p>Loading sender accounts...</p>}

        {senderQuery.isError && (
          <p className="form-error">
            Unable to load sender accounts. Please refresh.
          </p>
        )}

        {!senderQuery.isLoading &&
          !senderQuery.isError &&
          senderQuery.data?.length === 0 && (
            <div className="empty-senders">
              <h3>No sender accounts found</h3>
              <p>Add a sender account before composing an email.</p>
            </div>
          )}

        <form className="compose-form">
          <div className="form-field">
            <label htmlFor="senderId">From</label>

            <select id="senderId" {...register('senderId')}>
              <option value="">Select sender account</option>

              {senderQuery.data?.map((sender) => (
                <option key={sender.id} value={sender.id}>
                  {sender.displayName} ({sender.email}) — {sender.status}
                </option>
              ))}
            </select>

            {errors.senderId && (
              <span className="form-error">{errors.senderId.message}</span>
            )}
          </div>

          <div className="form-field">
            <label htmlFor="recipient">To</label>

            <input
              id="recipient"
              type="email"
              placeholder="recipient@example.com"
              {...register('recipient')}
            />

            {errors.recipient && (
              <span className="form-error">{errors.recipient.message}</span>
            )}
          </div>

          <div className="form-field">
            <label htmlFor="subject">Subject</label>

            <input
              id="subject"
              placeholder="Enter email subject"
              {...register('subject')}
            />

            {errors.subject && (
              <span className="form-error">{errors.subject.message}</span>
            )}
          </div>

          <div className="form-field">
            <label htmlFor="body">Message</label>

            <textarea
              id="body"
              rows="12"
              placeholder="Write your email..."
              {...register('body')}
            />

            {errors.body && (
              <span className="form-error">{errors.body.message}</span>
            )}
          </div>

          <div className="form-field">
            <label htmlFor="scheduledAt">Schedule delivery</label>

            <input
              id="scheduledAt"
              type="datetime-local"
              value={scheduledAt}
              onChange={(event) => setScheduledAt(event.target.value)}
            />

            <small>Leave empty if you only want to save a draft.</small>
          </div>

          {feedback && (
            <div className={`feedback ${feedback.type}`}>
              {feedback.message}
            </div>
          )}

          <div className="compose-actions">
            <button
              type="button"
              className="secondary-button"
              onClick={saveDraft}
              disabled={isPending || senderQuery.data?.length === 0}
            >
              {draftMutation.isPending
                ? <LoaderCircle size={17} className="spin" />
                : <Save size={17} />}
              Save draft
            </button>

            <button
              type="button"
              className="primary-button"
              onClick={scheduleEmail}
              disabled={isPending || senderQuery.data?.length === 0}
            >
              {scheduleMutation.isPending
                ? <LoaderCircle size={17} className="spin" />
                : <Clock size={17} />}
              Schedule email
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}